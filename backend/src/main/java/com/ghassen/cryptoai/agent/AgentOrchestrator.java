package com.ghassen.cryptoai.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ghassen.cryptoai.agent.llm.AnthropicMessagesClient;
import com.ghassen.cryptoai.agent.prompt.AgentPrompt;
import com.ghassen.cryptoai.agent.tools.AgentTool;
import com.ghassen.cryptoai.config.AppProperties;
import com.ghassen.cryptoai.domain.Opinion;
import com.ghassen.cryptoai.domain.OpinionTrigger;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AgentOrchestrator {

    public static final int MAX_TOOL_ITERATIONS = 10;
    public static final int MAX_TOKENS = 4096;

    private final List<AgentTool> tools;
    private final AnthropicMessagesClient anthropicClient;
    private final OpinionRepository opinionRepository;
    private final OpinionParser opinionParser;
    private final AppProperties props;
    private final ObjectMapper mapper;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public Opinion runCycle(String symbol, OpinionTrigger trigger, String triggerContext) {
        String correlationId = UUID.randomUUID().toString().substring(0, 8);
        MDC.put("correlationId", correlationId);
        MDC.put("symbol", symbol);
        try {
            log.info("Agent cycle start: symbol={} trigger={}", symbol, trigger);

            ArrayNode messages = mapper.createArrayNode();
            ObjectNode userMsg = mapper.createObjectNode();
            userMsg.put("role", "user");
            userMsg.putArray("content").addObject().put("type", "text")
                    .put("text", AgentPrompt.userMessage(symbol, triggerContext));
            messages.add(userMsg);

            ArrayNode toolCallsLog = mapper.createArrayNode();
            String finalText = null;

            for (int iter = 0; iter < MAX_TOOL_ITERATIONS; iter++) {
                ObjectNode requestBody = buildRequestBody(messages);
                JsonNode response;
                try {
                    response = anthropicClient.createMessage(requestBody);
                } catch (Exception e) {
                    log.error("LLM call failed at iter {}: {}", iter, e.getMessage());
                    throw e;
                }

                String stopReason = response.path("stop_reason").asText();
                JsonNode content = response.path("content");

                ObjectNode assistantMsg = mapper.createObjectNode();
                assistantMsg.put("role", "assistant");
                assistantMsg.set("content", content);
                messages.add(assistantMsg);

                if ("end_turn".equals(stopReason) || "stop_sequence".equals(stopReason)) {
                    finalText = extractText(content);
                    break;
                }

                if ("tool_use".equals(stopReason)) {
                    ObjectNode toolResultMsg = mapper.createObjectNode();
                    toolResultMsg.put("role", "user");
                    ArrayNode toolResults = toolResultMsg.putArray("content");

                    for (JsonNode block : content) {
                        if ("tool_use".equals(block.path("type").asText())) {
                            String toolName = block.path("name").asText();
                            String toolUseId = block.path("id").asText();
                            JsonNode toolInput = block.path("input");

                            String result = executeTool(toolName, toolInput);

                            ObjectNode resultBlock = toolResults.addObject();
                            resultBlock.put("type", "tool_result");
                            resultBlock.put("tool_use_id", toolUseId);
                            resultBlock.put("content", result);

                            ObjectNode logEntry = toolCallsLog.addObject();
                            logEntry.put("tool", toolName);
                            logEntry.set("input", toolInput);
                            logEntry.put("resultPreview", result.length() > 500
                                    ? result.substring(0, 500) + "..." : result);
                            logEntry.put("iteration", iter);
                        } else if ("text".equals(block.path("type").asText())) {
                            // Intermediate thinking text, ignored
                        }
                    }
                    messages.add(toolResultMsg);
                    continue;
                }

                // Unknown stop reason
                finalText = extractText(content);
                log.warn("Unexpected stop_reason={}, attempting to parse anyway", stopReason);
                break;
            }

            if (finalText == null || finalText.isBlank()) {
                throw new RuntimeException("LLM returned no final text after " + MAX_TOOL_ITERATIONS + " iterations");
            }

            Opinion parsed = opinionParser.parse(finalText, symbol, trigger, triggerContext);
            parsed.setToolCalls(toolCallsLog.toString());
            Opinion saved = opinionRepository.save(parsed);
            log.info("Opinion saved id={} direction={} confidence={} alert={}",
                    saved.getId(), saved.getDirection(), saved.getConfidence(), saved.getAlertLevel());

            eventPublisher.publishEvent(new OpinionEmittedEvent(this, saved));
            return saved;
        } finally {
            MDC.clear();
        }
    }

    private ObjectNode buildRequestBody(ArrayNode messages) {
        ObjectNode body = mapper.createObjectNode();
        body.put("model", props.getAnthropic().getModelAgent());
        body.put("max_tokens", MAX_TOKENS);
        body.put("system", AgentPrompt.SYSTEM);
        body.set("messages", messages);
        body.set("tools", toolsToSchema());
        return body;
    }

    private ArrayNode toolsToSchema() {
        ArrayNode arr = mapper.createArrayNode();
        for (AgentTool t : tools) {
            ObjectNode toolDef = arr.addObject();
            toolDef.put("name", t.name());
            toolDef.put("description", t.description());
            toolDef.set("input_schema", t.inputSchema());
        }
        return arr;
    }

    private String executeTool(String name, JsonNode input) {
        for (AgentTool t : tools) {
            if (t.name().equals(name)) {
                try {
                    String result = t.execute(input);
                    log.debug("Tool {} executed input={} resultLen={}", name, input, result.length());
                    return result;
                } catch (Exception e) {
                    log.error("Tool {} failed: {}", name, e.getMessage());
                    return "{\"error\":\"" + e.getMessage().replace("\"", "'") + "\"}";
                }
            }
        }
        log.warn("Tool not found: {}", name);
        return "{\"error\":\"unknown tool: " + name + "\"}";
    }

    private String extractText(JsonNode content) {
        if (content == null || !content.isArray()) return "";
        StringBuilder sb = new StringBuilder();
        for (JsonNode block : content) {
            if ("text".equals(block.path("type").asText())) {
                sb.append(block.path("text").asText());
            }
        }
        return sb.toString();
    }
}
