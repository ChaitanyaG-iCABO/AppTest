package com.icabo.rules.context;

import com.icabo.rules.entity.RuleReference;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Context for RuleSet evaluation.
 * Contains rule references, logic operator, and shared field values.
 * 
 * Supports three evaluation modes:
 * 1. Boolean aggregation: logic = AND/OR, returnType = boolean
 * 2. Decision-based: evaluationStrategy = PRIORITY/ALL-MATCH/MAX/MIN/AT-LEAST-ONE/AT-LEAST-N/ALL/MAJORITY
 * 3. Heterogeneous: returnType = context (returns all individual results)
 */
public class RuleSetContext extends RuleContext {
    private String name;  // RuleSet name/identifier
    private List<RuleReference> rules;  // Rule references to evaluate
    private String logic;  // AND, OR (for boolean returnType)
    private String evaluationStrategy;  // PRIORITY, ALL-MATCH, MAX, MIN, AT-LEAST-ONE, AT-LEAST-N, ALL, MAJORITY
    private Integer minimumMatches;  // For AT-LEAST-N strategy: minimum number of matches required
    private String returnType;  // boolean, string, date, number, enum, or context
    private Map<String, Object> sharedFieldValues;  // Shared values across all rules
    private Map<String, Map<String, Object>> ruleSpecificValues;  // Rule-specific values

    public RuleSetContext() {
        this.rules = new ArrayList<>();
        this.sharedFieldValues = new HashMap<>();
        this.ruleSpecificValues = new HashMap<>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<RuleReference> getRules() {
        return rules;
    }

    public void setRules(List<RuleReference> rules) {
        this.rules = rules;
    }

    public void addRule(RuleReference rule) {
        this.rules.add(rule);
    }

    public void addRule(String ruleName) {
        this.rules.add(new RuleReference(ruleName));
    }

    public String getLogic() {
        return logic;
    }

    public void setLogic(String logic) {
        this.logic = logic;
    }

    public String getReturnType() {
        return returnType;
    }

    public void setReturnType(String returnType) {
        this.returnType = returnType;
    }

    public String getEvaluationStrategy() {
        return evaluationStrategy;
    }

    public void setEvaluationStrategy(String evaluationStrategy) {
        this.evaluationStrategy = evaluationStrategy;
    }

    public Integer getMinimumMatches() {
        return minimumMatches;
    }

    public void setMinimumMatches(Integer minimumMatches) {
        this.minimumMatches = minimumMatches;
    }

    public Map<String, Object> getSharedFieldValues() {
        return sharedFieldValues;
    }

    public void setSharedFieldValues(Map<String, Object> sharedFieldValues) {
        this.sharedFieldValues = sharedFieldValues;
    }

    public void addSharedFieldValue(String field, Object value) {
        this.sharedFieldValues.put(field, value);
    }

    public Map<String, Map<String, Object>> getRuleSpecificValues() {
        return ruleSpecificValues;
    }

    public void setRuleSpecificValues(Map<String, Map<String, Object>> ruleSpecificValues) {
        this.ruleSpecificValues = ruleSpecificValues;
    }

    public void addRuleSpecificValue(String ruleName, String field, Object value) {
        this.ruleSpecificValues.computeIfAbsent(ruleName, k -> new HashMap<>()).put(field, value);
    }

    public Map<String, Object> getFieldValuesForRule(String ruleName) {
        Map<String, Object> merged = new HashMap<>(sharedFieldValues);
        if (ruleSpecificValues.containsKey(ruleName)) {
            merged.putAll(ruleSpecificValues.get(ruleName));
        }
        return merged;
    }

    @Override
    public String toString() {
        return "RuleSetContext{" +
                "name='" + name + '\'' +
                ", rules=" + rules +
                ", logic='" + logic + '\'' +
                ", evaluationStrategy='" + evaluationStrategy + '\'' +
                ", minimumMatches=" + minimumMatches +
                ", returnType='" + returnType + '\'' +
                ", sharedFieldValues=" + sharedFieldValues +
                ", ruleSpecificValues=" + ruleSpecificValues +
                '}';
    }
}
