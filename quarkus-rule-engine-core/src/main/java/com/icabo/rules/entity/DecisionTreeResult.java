package com.icabo.rules.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Result of decision tree evaluation.
 * 
 * Contains the matched value and debugging information about the match path.
 * 
 * Example result for successful BEST_MATCH:
 * - value: "101001"
 * - matchType: BEST_MATCH
 * - matchedPath: ["DEPOSIT", "USD", "*"]
 * - matchedDepth: 3
 * - success: true
 * 
 * Example result for DEFAULT fallback:
 * - value: "999999"
 * - matchType: DEFAULT
 * - matchedPath: ["DEPOSIT"]
 * - matchedDepth: 1
 * - success: true
 */
public class DecisionTreeResult {
    
    /**
     * Type of match that occurred.
     */
    public enum MatchType {
        /** Exact match found at all levels */
        EXACT,
        
        /** Best match found (may include wildcards) */
        BEST,
        
        /** No match found, using default value */
        DEFAULT,
        
        /** No match and no default available */
        NO_MATCH
    }
    
    private Object value;                   // The matched or default value
    private MatchType matchType;            // Type of match
    private List<String> matchedPath;       // Path of matched values (for debugging)
    private int matchedDepth;               // Depth reached in tree (0-based)
    private boolean success;                // True if value was found
    private String errorMessage;            // Error details if success = false
    
    public DecisionTreeResult() {
        this.matchedPath = new ArrayList<>();
        this.matchedDepth = 0;
        this.success = false;
        this.matchType = MatchType.NO_MATCH;
    }
    
    /**
     * Create a successful result.
     */
    public static DecisionTreeResult success(Object value, MatchType matchType, List<String> path, int depth) {
        DecisionTreeResult result = new DecisionTreeResult();
        result.setValue(value);
        result.setMatchType(matchType);
        result.setMatchedPath(path != null ? path : new ArrayList<>());
        result.setMatchedDepth(depth);
        result.setSuccess(true);
        return result;
    }
    
    /**
     * Create a failure result.
     */
    public static DecisionTreeResult failure(String errorMessage) {
        DecisionTreeResult result = new DecisionTreeResult();
        result.setSuccess(false);
        result.setErrorMessage(errorMessage);
        result.setMatchType(MatchType.NO_MATCH);
        return result;
    }
    
    public Object getValue() {
        return value;
    }
    
    public void setValue(Object value) {
        this.value = value;
    }
    
    public MatchType getMatchType() {
        return matchType;
    }
    
    public void setMatchType(MatchType matchType) {
        this.matchType = matchType;
    }
    
    public List<String> getMatchedPath() {
        return matchedPath;
    }
    
    public void setMatchedPath(List<String> matchedPath) {
        this.matchedPath = matchedPath;
    }
    
    public void addToPath(String value) {
        this.matchedPath.add(value);
    }
    
    public int getMatchedDepth() {
        return matchedDepth;
    }
    
    public void setMatchedDepth(int matchedDepth) {
        this.matchedDepth = matchedDepth;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    /**
     * Get human-readable path string.
     */
    public String getPathString() {
        return String.join(" → ", matchedPath);
    }
    
    @Override
    public String toString() {
        return "DecisionTreeResult{" +
                "value=" + value +
                ", matchType=" + matchType +
                ", matchedPath=" + matchedPath +
                ", matchedDepth=" + matchedDepth +
                ", success=" + success +
                (errorMessage != null ? ", errorMessage='" + errorMessage + '\'' : "") +
                '}';
    }
}
