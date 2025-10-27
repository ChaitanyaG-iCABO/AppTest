package com.icabo.rules.entity;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a reference to a rule within a RuleSet.
 * Can include optional parameters to override rule behavior at runtime.
 * 
 * For decision-based evaluation:
 * - decision: The value to return when this rule evaluates to true
 * - priority: Order of evaluation (1 = highest priority)
 */
public class RuleReference {
    private String ref;  // Rule name/ID to reference
    private Map<String, Object> params;  // Optional runtime parameters
    
    // Decision-based evaluation fields
    private Object decision;  // Value to return when rule is true (String, Number, Date, etc.)
    private Integer priority;  // Priority for evaluation order (1 = highest)

    public RuleReference() {
        this.params = new HashMap<>();
    }

    public RuleReference(String ref) {
        this.ref = ref;
        this.params = new HashMap<>();
    }

    public RuleReference(String ref, Map<String, Object> params) {
        this.ref = ref;
        this.params = params != null ? params : new HashMap<>();
    }

    public String getRef() {
        return ref;
    }

    public void setRef(String ref) {
        this.ref = ref;
    }

    public Map<String, Object> getParams() {
        return params;
    }

    public void setParams(Map<String, Object> params) {
        this.params = params;
    }

    public Object getDecision() {
        return decision;
    }

    public void setDecision(Object decision) {
        this.decision = decision;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    @Override
    public String toString() {
        return "RuleReference{" +
                "ref='" + ref + '\'' +
                ", params=" + params +
                ", decision=" + decision +
                ", priority=" + priority +
                '}';
    }
}
