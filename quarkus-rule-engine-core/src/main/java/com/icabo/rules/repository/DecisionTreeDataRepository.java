package com.icabo.rules.repository;

import com.icabo.rules.entity.DecisionTreeDefinition;

/**
 * Repository interface for loading decision tree definitions.
 * 
 * Implementations can load trees from different sources:
 * - Database (GLDecisionTreeDataRepository)
 * - JSON files (JsonDecisionTreeDataRepository)
 * - Configuration files
 * - External APIs
 * 
 * Trees are typically loaded at application startup and cached in memory.
 */
public interface DecisionTreeDataRepository {
    
    /**
     * Load a decision tree definition by name.
     * 
     * @param treeName Unique identifier of the tree to load
     * @return DecisionTreeDefinition containing tree structure and metadata
     * @throws IllegalArgumentException if tree not found
     */
    DecisionTreeDefinition loadTreeDefinition(String treeName);
    
    /**
     * Reload a tree definition from the data source.
     * Used to refresh tree after configuration changes.
     * 
     * @param treeName Name of tree to reload
     * @return Updated DecisionTreeDefinition
     * @throws IllegalArgumentException if tree not found
     */
    DecisionTreeDefinition reloadTree(String treeName);
    
    /**
     * Check if this repository supports the given tree name.
     * Used to route tree loading requests to the correct repository when multiple repositories exist.
     * 
     * @param treeName Name of the tree (e.g., "GL_ACCOUNT_MAPPING", "HANDLER_MATCHING")
     * @return true if this repository can load this specific tree
     */
    boolean supports(String treeName);
    
}