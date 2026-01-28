package org.example.shortlink.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;

public class ConfigLoader {
    private static JsonNode config;

    static {
        try {
            ObjectMapper mapper = new ObjectMapper();
            InputStream is = ConfigLoader.class.getClassLoader().getResourceAsStream("config.json");
            config = mapper.readTree(is);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load config", e);
        }
    }

    public static long getDefaultTtlSeconds() {
        return config.get("default_ttl_seconds").asLong();
    }

    public static int getDefaultMaxClicks() {
        return config.get("default_max_clicks").asInt();
    }

    public static int getCleanupIntervalMinutes() {
        return config.get("cleanup_interval_minutes").asInt();
    }
}