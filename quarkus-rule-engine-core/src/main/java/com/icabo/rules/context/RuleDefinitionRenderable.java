package com.icabo.rules.context;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Implemented by rule context types that can contribute a compact rule definition JSON.
 */
public interface RuleDefinitionRenderable {
    /**
     * Populate the supplied root node with rule-type-specific fields (e.g., rules array, logicalOperator).
     * Implementations should NOT add generic fields like ruleName or type; those are handled by the engine.
     */
    void renderDefinition(ObjectNode root, ObjectMapper mapper);
}
