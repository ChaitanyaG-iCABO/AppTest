package com.icabo.rules.context;

import java.util.HashMap;
import java.util.Map;

public class RuleContext {
    private final Map<String, Object> attributes = new HashMap<>();

    public void set(String key, Object value) {
        attributes.put(key, value);
    }

    public <T> T get(String key, Class<T> type) {
        Object value = attributes.get(key);
        if (value == null) {
            return null;
        }
        return type.cast(value);
    }

    public boolean contains(String key) {
        return attributes.containsKey(key);
    }

    public Map<String, Object> getAll() {
        return attributes;
    }
}
