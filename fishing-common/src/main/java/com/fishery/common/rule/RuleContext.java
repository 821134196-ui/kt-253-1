package com.fishery.common.rule;

import lombok.Data;

import java.util.Map;

@Data
public class RuleContext {

    private Object data;
    private Map<String, Object> attributes;
    private boolean passed = true;
    private String failedRule;
    private String failedMessage;
    private Integer failedCode;

    public Object getAttribute(String key) {
        return attributes == null ? null : attributes.get(key);
    }

    @SuppressWarnings("unchecked")
    public <T> T getAttribute(String key, Class<T> clazz) {
        Object value = getAttribute(key);
        return value == null ? null : (T) value;
    }

    public void setAttribute(String key, Object value) {
        if (attributes == null) {
            attributes = new java.util.HashMap<>();
        }
        attributes.put(key, value);
    }

    @SuppressWarnings("unchecked")
    public <T> T getDataAs(Class<T> clazz) {
        return (T) data;
    }

    public void fail(String ruleName, String message, Integer code) {
        this.passed = false;
        this.failedRule = ruleName;
        this.failedMessage = message;
        this.failedCode = code;
    }
}
