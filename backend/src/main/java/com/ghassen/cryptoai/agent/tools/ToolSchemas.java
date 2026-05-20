package com.ghassen.cryptoai.agent.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

public class ToolSchemas {
    private static final ObjectMapper M = new ObjectMapper();

    public static JsonNode symbolOnly() {
        ObjectNode root = M.createObjectNode();
        root.put("type", "object");
        ObjectNode props = root.putObject("properties");
        props.putObject("symbol").put("type", "string").put("description", "Symbol like BTCUSDT");
        root.putArray("required").add("symbol");
        return root;
    }

    public static JsonNode symbolAndTimeframe() {
        ObjectNode root = M.createObjectNode();
        root.put("type", "object");
        ObjectNode props = root.putObject("properties");
        props.putObject("symbol").put("type", "string");
        props.putObject("timeframe").put("type", "string").put("description", "15m, 1h, 4h, or 1d");
        root.putArray("required").add("symbol").add("timeframe");
        return root;
    }

    public static JsonNode noParams() {
        ObjectNode root = M.createObjectNode();
        root.put("type", "object");
        root.putObject("properties");
        return root;
    }

    public static JsonNode recentNews() {
        ObjectNode root = M.createObjectNode();
        root.put("type", "object");
        ObjectNode props = root.putObject("properties");
        props.putObject("hours").put("type", "integer").put("description", "How many hours back to look");
        return root;
    }

    public static JsonNode recentCandles() {
        ObjectNode root = M.createObjectNode();
        root.put("type", "object");
        ObjectNode props = root.putObject("properties");
        props.putObject("symbol").put("type", "string");
        props.putObject("timeframe").put("type", "string");
        props.putObject("limit").put("type", "integer").put("description", "Max 50");
        root.putArray("required").add("symbol").add("timeframe");
        return root;
    }

    public static JsonNode previousOpinions() {
        ObjectNode root = M.createObjectNode();
        root.put("type", "object");
        ObjectNode props = root.putObject("properties");
        props.putObject("symbol").put("type", "string");
        props.putObject("limit").put("type", "integer");
        root.putArray("required").add("symbol");
        return root;
    }
}
