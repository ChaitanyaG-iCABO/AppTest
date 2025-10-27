package com.icabo.rules.context;

import com.icabo.rules.entity.Condition;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Context for Boolean/Conditional Rule evaluation.
 * 
 * New Design:
 * - Supports field-based conditions (e.g., "age >= 18")
 * - Stores runtime field values in a Map
 * - Uses Condition objects with field, operator, value, valueType
 * 
 * Example JSON:
 * {
 *   "type": "rule",
 *   "name": "CheckEligibility",
 *   "returnType": "boolean",
 *   "logic": "AND",
 *   "conditions": [
 *     {"field": "age", "operator": ">=", "value": 18, "valueType": "number"},
 *     {"field": "creditScore", "operator": ">=", "value": 700, "valueType": "number"}
 *   ]
 * }
 */
public class BooleanRuleContext extends RuleContext implements RuleDefinitionRenderable {
    
    /**
     * List of conditions to evaluate
     */
    private List<Condition> conditions;
    
    /**
     * Logical operator for combining conditions: "AND" or "OR"
     * Default: "AND"
     */
    private String logic;
    
    /**
     * Runtime field values extracted from the context
     * Key: field name (e.g., "age", "creditScore")
     * Value: field value (e.g., 25, 750)
     */
    private Map<String, Object> fieldValues;
    
    public BooleanRuleContext() {
        this.fieldValues = new HashMap<>();
        this.logic = "AND"; // Default to AND
    }
    
    public List<Condition> getConditions() {
        return conditions;
    }
    
    public void setConditions(List<Condition> conditions) {
        this.conditions = conditions;
    }
    
    public String getLogic() {
        return logic;
    }
    
    public void setLogic(String logic) {
        this.logic = logic;
    }
    
    public Map<String, Object> getFieldValues() {
        return fieldValues;
    }
    
    public void setFieldValues(Map<String, Object> fieldValues) {
        this.fieldValues = fieldValues;
    }
    
    /**
     * Helper method to set a field value
     */
    public void setFieldValue(String fieldName, Object value) {
        this.fieldValues.put(fieldName, value);
    }
    
    /**
     * Helper method to get a field value
     */
    public Object getFieldValue(String fieldName) {
        return this.fieldValues.get(fieldName);
    }

    @Override
    public void renderDefinition(com.fasterxml.jackson.databind.node.ObjectNode root, com.fasterxml.jackson.databind.ObjectMapper mapper) {
        if (getLogic() != null) {
            root.put("logic", getLogic());
        }
        
        var conditionsArray = mapper.createArrayNode();
        if (conditions != null) {
            for (Condition condition : conditions) {
                var conditionNode = mapper.createObjectNode();
                conditionNode.put("field", condition.getField());
                conditionNode.put("operator", condition.getOperator());
                conditionNode.putPOJO("value", condition.getValue());
                conditionNode.put("valueType", condition.getValueType());
                conditionsArray.add(conditionNode);
            }
        }
        root.set("conditions", conditionsArray);
    }
}
