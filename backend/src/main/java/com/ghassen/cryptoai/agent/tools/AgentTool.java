package com.ghassen.cryptoai.agent.tools;

import com.fasterxml.jackson.databind.JsonNode;

public interface AgentTool {

    String name();

    String description();

    /** JSON Schema for tool input as a Jackson JsonNode (object). */
    JsonNode inputSchema();

    /** Execute the tool with the given input and return a JSON-encoded result string. */
    String execute(JsonNode input);
}
