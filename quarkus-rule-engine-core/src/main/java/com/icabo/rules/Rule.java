package com.icabo.rules;

import com.icabo.rules.context.RuleContext;

/**
 * Rule interface supporting two evaluation modes:
 * 1. Evaluate with a pre-built context object
 * 2. Evaluate with a rule JSON (delegated to implementing app via RuleDataRepository)
 */
public interface Rule<C extends RuleContext, T> {
    
    /**
     * Evaluate the rule with a pre-built context.
     * @param context the rule context containing input data
     * @return the evaluation result
     */
    T evaluate(C context);
    
    /**
     * Evaluate the rule by fetching rule JSON by name from the app's database.
     * The implementation should:
     * 1. Use RuleDataRepository to fetch the rule JSON by ruleName
     * 2. Parse the JSON to build the context
     * 3. Merge runtime context if provided (e.g., effectiveDate for DATE rules)
     * 4. Call evaluate(context)
     * 
     * @param ruleName the name of the rule to fetch and evaluate
     * @param runtimeContext optional runtime context to merge with stored rule (can be null)
     * @return the evaluation result
     */
    T evaluateByName(String ruleName, C context);
    
    /**
     * Prepare/construct rule JSON from a canonical context object for storage.
     * This ensures consistency of rule JSON format across all functional area apps.
     * 
     * Example for GL_LOOKUP:
     * {
     *   "type": "GL_LOOKUP",
     *   "financialOperationType": "DEPOSIT",
     *   "productType": "SAVINGS",
     *   ...
     * }
     * 
     * @param context the canonical context object containing rule definition
     * @return JSON string representation of the rule for storage
     */
    String prepareRuleJson(C context);
    
    /**
     * Get the rule type for this rule implementation.
     * @return the rule type
     */
    RuleType getRuleType();
}
