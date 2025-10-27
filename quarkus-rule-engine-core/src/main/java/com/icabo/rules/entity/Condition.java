package com.icabo.rules.entity;

/**
 * Represents a single condition in a rule.
 * A condition compares a field from the context against a value using an operator.
 * 
 * Example:
 * {
 *   "field": "age",
 *   "operator": ">=",
 *   "value": 18,
 *   "valueType": "number"
 * }
 */
public class Condition {
    
    /**
     * The field name from the context to evaluate (e.g., "age", "creditScore", "isActive")
     */
    public String field;
    
    /**
     * The comparison operator: ">", "<", ">=", "<=", "==", "!="
     */
    public String operator;
    
    /**
     * The value to compare against (can be any type based on valueType)
     */
    public Object value;
    
    /**
     * The type of the value: "number", "string", "boolean"
     * This helps in proper type conversion and comparison
     */
    public String valueType;
    
    public Condition() {
    }
    
    public Condition(String field, String operator, Object value, String valueType) {
        this.field = field;
        this.operator = operator;
        this.value = value;
        this.valueType = valueType;
    }
    
    public String getField() {
        return field;
    }
    
    public void setField(String field) {
        this.field = field;
    }
    
    public String getOperator() {
        return operator;
    }
    
    public void setOperator(String operator) {
        this.operator = operator;
    }
    
    public Object getValue() {
        return value;
    }
    
    public void setValue(Object value) {
        this.value = value;
    }
    
    public String getValueType() {
        return valueType;
    }
    
    public void setValueType(String valueType) {
        this.valueType = valueType;
    }
    
    @Override
    public String toString() {
        return String.format("Condition{field='%s', operator='%s', value=%s, valueType='%s'}", 
            field, operator, value, valueType);
    }
}
