package com.icabo.rules.context;

import com.icabo.rules.entity.DateOperation;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Context for DATE_PERIOD rule evaluation.
 * 
 * New Design:
 * - Supports field-based base dates (e.g., "accountOpeningDate")
 * - Uses DateOperation objects with explicit ADD/SUBTRACT operations
 * - Stores runtime field values in a Map
 * 
 * Example JSON:
 * {
 *   "type": "rule",
 *   "ruleType": "DATE_PERIOD",
 *   "name": "CalculateMaturityDate",
 *   "returnType": "date",
 *   "definition": {
 *     "baseDate": "accountOpeningDate",
 *     "operations": [
 *       {"operation": "ADD", "durationType": "YEARS", "durationValue": 2},
 *       {"operation": "ADD", "durationType": "MONTHS", "durationValue": 6}
 *     ]
 *   }
 * }
 */
public class DatePeriodContext extends RuleContext implements RuleDefinitionRenderable {
    
    /**
     * Runtime field values (e.g., base dates)
     * Key: field name (e.g., "accountOpeningDate", "maturityDate")
     * Value: LocalDate value
     */
    private Map<String, Object> fieldValues;
    
    /**
     * List of date operations to apply sequentially
     */
    private List<DateOperation> operations;
    
    /**
     * Name of the base date field (for reference)
     */
    private String baseDateField;
    
    public DatePeriodContext() {
        this.fieldValues = new HashMap<>();
    }
    
    public Map<String, Object> getFieldValues() {
        return fieldValues;
    }
    
    public void setFieldValues(Map<String, Object> fieldValues) {
        this.fieldValues = fieldValues;
    }
    
    public List<DateOperation> getOperations() {
        return operations;
    }
    
    public void setOperations(List<DateOperation> operations) {
        this.operations = operations;
    }
    
    public String getBaseDateField() {
        return baseDateField;
    }
    
    public void setBaseDateField(String baseDateField) {
        this.baseDateField = baseDateField;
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
    
    /**
     * Helper method to get a date field value.
     * Supports both LocalDate objects and String representations (YYYY-MM-DD format).
     */
    public LocalDate getDateValue(String fieldName) {
        Object value = fieldValues.get(fieldName);
        if (value instanceof LocalDate) {
            return (LocalDate) value;
        } else if (value instanceof String) {
            try {
                return LocalDate.parse((String) value);
            } catch (Exception e) {
                throw new IllegalArgumentException(
                    "Invalid date format for field '" + fieldName + "': " + value + 
                    ". Expected format: YYYY-MM-DD", e);
            }
        }
        return null;
    }
    
    /**
     * Check if custom operations are provided (for runtime override)
     */
    public boolean hasCustomOperations() {
        return operations != null && !operations.isEmpty();
    }

    @Override
    public void renderDefinition(com.fasterxml.jackson.databind.node.ObjectNode root, com.fasterxml.jackson.databind.ObjectMapper mapper) {
        if (baseDateField != null) {
            root.put("baseDate", baseDateField);
        }
        
        var operationsArray = mapper.createArrayNode();
        if (operations != null) {
            for (DateOperation op : operations) {
                var opNode = mapper.createObjectNode();
                opNode.put("operation", op.getOperation());
                opNode.put("durationType", op.getDurationType());
                opNode.put("durationValue", op.getDurationValue());
                operationsArray.add(opNode);
            }
        }
        root.set("operations", operationsArray);
    }
}
