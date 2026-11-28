package com.example.pos_bridge.protocol;

import tools.jackson.databind.JsonNode;

public record Request(String id, String type, JsonNode payload) {
}