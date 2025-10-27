package com.icabo.rules;

/**
 * Defines the type of rule evaluation logic.
 * These are used within "type=rule" (simple rules).
 * 
 * Hierarchy:
 * - type = "rule" | "ruleSet" | "decisionTree"  (execution pattern)
 * - ruleType = BOOLEAN | DATE_PERIOD | GL_LOOKUP | etc. (evaluation logic)
 */
public enum RuleType {
    /**
     * Condition-based evaluation returning boolean.
     * Evaluates conditions against runtime field values.
     */
    BOOLEAN,
    
    /**
     * Period-based date calculation.
     * Calculates a date by applying sequential operations (ADD/SUBTRACT periods).
     */
    DATE_PERIOD,
    
    /**
     * Literal date value.
     * Returns a static or field-referenced date value.
     */
    DATE_LITERAL,
    
    /**
     * GL code lookup/resolution.
     * Resolves GL code based on matching criteria.
     * 
     * @deprecated Use DecisionTree with EXACT_MATCH strategy instead.
     *             This provides better performance with startup caching
     *             and a more generic, reusable pattern.
     */
    @Deprecated
    GL_LOOKUP,
    
    // Legacy/deprecated - kept for backward compatibility
    @Deprecated
    NUMBER,
    
    @Deprecated
    STRING,
    
    @Deprecated
    DATE  // Use DATE_PERIOD or DATE_LITERAL instead
}
