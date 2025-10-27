package com.icabo.rules.entity;

/**
 * Represents a single date operation in a DATE_PERIOD rule.
 * An operation adds or subtracts a duration from a date.
 * 
 * Example:
 * {
 *   "operation": "ADD",
 *   "durationType": "YEARS",
 *   "durationValue": 2
 * }
 * 
 * This would add 2 years to the base date.
 */
public class DateOperation {
    
    /**
     * The operation type: "ADD" or "SUBTRACT"
     */
    private String operation;
    
    /**
     * The type of duration: "YEARS", "MONTHS", "WEEKS", "DAYS"
     */
    private String durationType;
    
    /**
     * The numeric value of the duration (always positive)
     */
    private int durationValue;
    
    public DateOperation() {
    }
    
    public DateOperation(String operation, String durationType, int durationValue) {
        this.operation = operation;
        this.durationType = durationType;
        this.durationValue = durationValue;
    }
    
    public String getOperation() {
        return operation;
    }
    
    public void setOperation(String operation) {
        this.operation = operation;
    }
    
    public String getDurationType() {
        return durationType;
    }
    
    public void setDurationType(String durationType) {
        this.durationType = durationType;
    }
    
    public int getDurationValue() {
        return durationValue;
    }
    
    public void setDurationValue(int durationValue) {
        this.durationValue = durationValue;
    }
    
    @Override
    public String toString() {
        return String.format("DateOperation{operation='%s', durationType='%s', durationValue=%d}", 
            operation, durationType, durationValue);
    }
}
