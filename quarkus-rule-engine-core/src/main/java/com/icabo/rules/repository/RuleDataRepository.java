package com.icabo.rules.repository;

import java.util.List;
import java.util.Map;

/**
 * Generic repository interface for accessing rule data.
 * Must be implemented by apps that store rules (e.g., quarkus-transaction, quarkus-account).
 * 
 * This interface provides data access only - the evaluation logic resides in the rule-engine.
 * Each implementing app is responsible for:
 * 1. Loading data from their database/storage
 * 2. Converting to appropriate POJO format
 * 3. Returning typed data based on rule type
 * 4. Fetching rule JSON by name for evaluation
 */
public interface RuleDataRepository {
    
    /**
     * Retrieve all rule data items for a specific rule type.
     * 
     * @param ruleType The type of rule (e.g., "GL_LOOKUP", "DATE", "BOOLEAN")
     * @param dataClass The class type to return (e.g., GlRule.class)
     * @return List of rule data objects
     */
    <T> List<T> findAllByType(String ruleType, Class<T> dataClass);
    
    /**
     * Fetch rule JSON by rule name.
     * This is used when evaluating rules by name instead of passing the full rule JSON.
     * 
     * @param ruleName The name of the rule to fetch
     * @return Rule JSON as a Map, or null if not found
     */
    Map<String, Object> getRuleJsonByName(String ruleName);
    
    /**
     * Reload/refresh the rules from the data store for a specific type.
     * Called when rules are updated and need to be reloaded.
     * 
     * @param ruleType The type of rule to reload
     */
    void reload(String ruleType);
    
    /**
     * Check if this repository supports the given rule type.
     * 
     * @param ruleType The type of rule to check
     * @return true if this repository can provide data for this rule type
     */
    boolean supports(String ruleType);
}
