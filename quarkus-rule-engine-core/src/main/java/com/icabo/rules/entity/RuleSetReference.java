package com.icabo.rules.entity;

import java.util.HashMap;
import java.util.Map;

/**
 * Reference to a RuleSet within a NestedRuleSet.
 * Contains the RuleSet reference name and optional parameters to override.
 */
public class RuleSetReference {
    
    private String ref;  // Reference to the RuleSet name
    private Map<String, Object> params;  // Optional parameters to override
    private Object decision;  // Optional decision value for decision-based strategies
    private Integer priority;  // Optional priority for PRIORITY strategy (1 = highest)
    
    public RuleSetReference() {
        this.params = new HashMap<>();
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
        return "RuleSetReference{" +
                "ref='" + ref + '\'' +
                ", params=" + params +
                ", decision=" + decision +
                ", priority=" + priority +
                '}';
    }
}
