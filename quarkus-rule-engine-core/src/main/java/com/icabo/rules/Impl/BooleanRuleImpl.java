package com.icabo.rules.Impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.icabo.rules.Rule;
import com.icabo.rules.RuleType;
import com.icabo.rules.entity.Condition;
import com.icabo.rules.repository.RuleDataRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

import com.icabo.rules.context.BooleanRuleContext;
import com.icabo.rules.qualifiers.RuleTypeQualifier;

/**
 * Boolean/Conditional Rule Implementation.
 * 
 * NEW DESIGN:
 * - Supports field-based conditions (e.g., "age >= 18")
 * - Each condition compares a field from context against a value
 * - Supports multiple valueTypes: number, string, boolean
 * - Combines conditions using logic operator (AND/OR)
 * 
 * Example Rule JSON:
 * {
 *   "type": "rule",
 *   "name": "CheckCustomerEligibility",
 *   "returnType": "boolean",
 *   "logic": "AND",
 *   "conditions": [
 *     {"field": "age", "operator": ">=", "value": 18, "valueType": "number"},
 *     {"field": "creditScore", "operator": ">=", "value": 700, "valueType": "number"},
 *     {"field": "isActive", "operator": "==", "value": true, "valueType": "boolean"}
 *   ]
 * }
 * 
 * Usage:
 * BooleanRuleContext context = new BooleanRuleContext();
 * context.setConditions(conditions);
 * context.setLogic("AND");
 * context.setFieldValue("age", 25);
 * context.setFieldValue("creditScore", 750);
 * context.setFieldValue("isActive", true);
 * Boolean result = rule.evaluate(context);
 */
@ApplicationScoped
@RuleTypeQualifier(RuleType.BOOLEAN)
public class BooleanRuleImpl implements Rule<BooleanRuleContext,Boolean> {

    @Inject
    Instance<RuleDataRepository> ruleDataRepositories;

    @Inject
    ObjectMapper mapper;

    /**
     * Evaluate the rule by checking all conditions against field values from context.
     * 
     * @param context Contains conditions and fieldValues map
     * @return true if all conditions pass (AND) or any condition passes (OR)
     */
    @Override
    public Boolean evaluate(BooleanRuleContext context) {
        List<Condition> conditions = context.getConditions();
        String logic = context.getLogic();
        Map<String, Object> fieldValues = context.getFieldValues();
        
        if (conditions == null || conditions.isEmpty()) {
            throw new IllegalArgumentException("Conditions cannot be null or empty");
        }
        
        if (logic == null) {
            logic = "AND"; // Default to AND
        }
        
        // Initialize result based on logic operator
        boolean result = logic.equalsIgnoreCase("AND");
        
        for (Condition condition : conditions) {
            // Get the field value from context
            Object fieldValue = fieldValues.get(condition.getField());
            if (fieldValue == null) {
                throw new IllegalArgumentException("Field value not found for: " + condition.getField());
            }
            
            // Evaluate the condition
            boolean conditionMet = evaluateCondition(condition, fieldValue);
            
            // Combine with previous results based on logic operator
            if (logic.equalsIgnoreCase("OR")) {
                result = result || conditionMet;
                if (result) return true; // Short-circuit for OR
            } else { // AND
                result = result && conditionMet;
                if (!result) return false; // Short-circuit for AND
            }
        }
        
        return result;
    }
    
    /**
     * Evaluate a single condition by comparing field value against condition value.
     * Supports different value types: number, string, boolean
     */
    private boolean evaluateCondition(Condition condition, Object fieldValue) {
        String operator = condition.getOperator();
        Object expectedValue = condition.getValue();
        String valueType = condition.getValueType();
        
        // Type conversion and comparison based on valueType
        switch (valueType.toLowerCase()) {
            case "number":
                return compareNumbers(fieldValue, expectedValue, operator);
            case "string":
                return compareStrings(fieldValue, expectedValue, operator);
            case "boolean":
                return compareBooleans(fieldValue, expectedValue, operator);
            default:
                throw new IllegalArgumentException("Unsupported valueType: " + valueType);
        }
    }
    
    /**
     * Compare numeric values
     */
    private boolean compareNumbers(Object fieldValue, Object expectedValue, String operator) {
        double left = convertToDouble(fieldValue);
        double right = convertToDouble(expectedValue);
        
        return switch (operator) {
            case ">" -> left > right;
            case "<" -> left < right;
            case ">=" -> left >= right;
            case "<=" -> left <= right;
            case "==" -> left == right;
            case "!=" -> left != right;
            default -> throw new IllegalArgumentException("Invalid operator for numbers: " + operator);
        };
    }
    
    /**
     * Compare string values
     */
    private boolean compareStrings(Object fieldValue, Object expectedValue, String operator) {
        String left = fieldValue.toString();
        String right = expectedValue.toString();
        
        return switch (operator) {
            case "==" -> left.equals(right);
            case "!=" -> !left.equals(right);
            default -> throw new IllegalArgumentException("Invalid operator for strings: " + operator + ". Only == and != are supported.");
        };
    }
    
    /**
     * Compare boolean values
     */
    private boolean compareBooleans(Object fieldValue, Object expectedValue, String operator) {
        boolean left = convertToBoolean(fieldValue);
        boolean right = convertToBoolean(expectedValue);
        
        return switch (operator) {
            case "==" -> left == right;
            case "!=" -> left != right;
            default -> throw new IllegalArgumentException("Invalid operator for booleans: " + operator + ". Only == and != are supported.");
        };
    }
    
    /**
     * Convert value to double for numeric comparison
     */
    private double convertToDouble(Object value) {
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        try {
            return Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Cannot convert to number: " + value, e);
        }
    }
    
    /**
     * Convert value to boolean
     */
    private boolean convertToBoolean(Object value) {
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        return Boolean.parseBoolean(value.toString());
    }

    /**
     * Evaluate a rule by fetching it from the repository by name.
     * 
     * @param ruleName The name/ID of the rule to fetch
     * @param runtimeContext Optional runtime context with field values to merge
     * @return Boolean result of the evaluation
     */
    @Override
    public Boolean evaluateByName(String ruleName, BooleanRuleContext runtimeContext) {
        // Find the RuleDataRepository that supports BOOLEAN rules
        RuleDataRepository repository = ruleDataRepositories.stream()
            .filter(repo -> repo.supports(RuleType.BOOLEAN.name()))
            .findFirst()
            .orElseThrow(() -> new IllegalStateException(
                "No RuleDataRepository found that supports " + RuleType.BOOLEAN + 
                ". The functional app must implement RuleDataRepository interface."
            ));

        // Fetch rule JSON from the app's repository
        Map<String, Object> ruleJson = repository.getRuleJsonByName(ruleName);
        if (ruleJson == null) {
            throw new IllegalArgumentException("Rule not found: " + ruleName);
        }

        // Parse definition from JSON
        @SuppressWarnings("unchecked")
        Map<String, Object> definition = (Map<String, Object>) ruleJson.get("definition");
        if (definition == null) {
            throw new IllegalArgumentException("Rule definition not found for: " + ruleName);
        }

        // Build context from JSON
        BooleanRuleContext context = new BooleanRuleContext();
        
        // Set logic operator
        if (definition.containsKey("logic")) {
            context.setLogic(definition.get("logic").toString());
        }

        // Parse conditions from JSON
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> conditionsJson = (List<Map<String, Object>>) definition.get("conditions");
        if (conditionsJson != null) {
            List<Condition> conditions = new ArrayList<>();
            for (Map<String, Object> condJson : conditionsJson) {
                Condition condition = new Condition();
                condition.setField(condJson.get("field").toString());
                condition.setOperator(condJson.get("operator").toString());
                condition.setValue(condJson.get("value"));
                condition.setValueType(condJson.get("valueType").toString());
                conditions.add(condition);
            }
            context.setConditions(conditions);
        }

        // Merge runtime context if provided
        if (runtimeContext != null) {
            // Override logic if provided
            if (runtimeContext.getLogic() != null) {
                context.setLogic(runtimeContext.getLogic());
            }
            
            // Override conditions if provided
            if (runtimeContext.getConditions() != null) {
                context.setConditions(runtimeContext.getConditions());
            }
            
            // Merge field values
            if (runtimeContext.getFieldValues() != null && !runtimeContext.getFieldValues().isEmpty()) {
                context.getFieldValues().putAll(runtimeContext.getFieldValues());
            }
        }

        // Evaluate using the standard evaluate method
        return evaluate(context);
    }

    @Override
    public RuleType getRuleType() {
        return RuleType.BOOLEAN;
    }

    /**
     * Prepare rule JSON from context for storage.
     * Creates a JSON representation in the new format with conditions.
     * 
     * @param context The context containing conditions
     * @return JSON string representation
     */
    @Override
    public String prepareRuleJson(BooleanRuleContext context) {
        try {
            ObjectNode json = mapper.createObjectNode();
            json.put("type", "rule");
            json.put("ruleType", RuleType.BOOLEAN.name());
            json.put("returnType", "boolean");
            
            // Build definition object
            ObjectNode definition = mapper.createObjectNode();
            
            // Add logic operator
            if (context.getLogic() != null) {
                definition.put("logic", context.getLogic());
            } else {
                definition.put("logic", "AND"); // Default
            }
            
            // Add conditions array
            ArrayNode conditionsArray = mapper.createArrayNode();
            List<Condition> conditions = context.getConditions();
            
            if (conditions != null) {
                for (Condition condition : conditions) {
                    ObjectNode conditionNode = mapper.createObjectNode();
                    conditionNode.put("field", condition.getField());
                    conditionNode.put("operator", condition.getOperator());
                    conditionNode.putPOJO("value", condition.getValue());
                    conditionNode.put("valueType", condition.getValueType());
                    conditionsArray.add(conditionNode);
                }
            }
            definition.set("conditions", conditionsArray);
            
            json.set("definition", definition);
            
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(json);
        } catch (Exception e) {
            throw new RuntimeException("Failed to prepare rule JSON", e);
        }
    }
}
