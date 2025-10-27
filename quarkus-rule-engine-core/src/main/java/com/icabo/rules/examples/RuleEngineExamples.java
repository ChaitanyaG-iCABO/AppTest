package com.icabo.rules.examples;

import com.icabo.rules.Impl.BooleanRuleImpl;
import com.icabo.rules.context.BooleanRuleContext;
import com.icabo.rules.entity.Condition;

import java.util.Arrays;
import java.util.List;

/**
 * Examples demonstrating the new field-based condition model.
 * This shows how to use the redesigned rule engine.
 */
public class RuleEngineExamples {

    public static void main(String[] args) {
        BooleanRuleImpl rule = new BooleanRuleImpl();
        
        // Example 1: Simple Age Check
        example1_SimpleAgeCheck(rule);
        
        // Example 2: Customer Eligibility (AND logic)
        example2_CustomerEligibility(rule);
        
        // Example 3: Premium Member Check (OR logic)
        example3_PremiumMemberCheck(rule);
        
        // Example 4: Mixed Types
        example4_MixedTypes(rule);
    }
    
    /**
     * Example 1: Simple Age Check
     * Rule: age >= 18
     */
    private static void example1_SimpleAgeCheck(BooleanRuleImpl rule) {
        System.out.println("=== Example 1: Simple Age Check ===");
        
        // Create context
        BooleanRuleContext context = new BooleanRuleContext();
        
        // Define condition: age >= 18
        Condition ageCondition = new Condition("age", ">=", 18, "number");
        context.setConditions(Arrays.asList(ageCondition));
        context.setLogic("AND");
        
        // Test Case 1: age = 25 (should pass)
        context.setFieldValue("age", 25);
        Boolean result1 = rule.evaluate(context);
        System.out.println("Age 25: " + result1); // true
        
        // Test Case 2: age = 16 (should fail)
        context.setFieldValue("age", 16);
        Boolean result2 = rule.evaluate(context);
        System.out.println("Age 16: " + result2); // false
        
        System.out.println();
    }
    
    /**
     * Example 2: Customer Eligibility Check
     * Rule: age >= 18 AND creditScore >= 700 AND isActive == true
     */
    private static void example2_CustomerEligibility(BooleanRuleImpl rule) {
        System.out.println("=== Example 2: Customer Eligibility (AND logic) ===");
        
        // Create context
        BooleanRuleContext context = new BooleanRuleContext();
        
        // Define multiple conditions
        List<Condition> conditions = Arrays.asList(
            new Condition("age", ">=", 18, "number"),
            new Condition("creditScore", ">=", 700, "number"),
            new Condition("isActive", "==", true, "boolean")
        );
        context.setConditions(conditions);
        context.setLogic("AND");
        
        // Test Case 1: All conditions pass
        context.setFieldValue("age", 25);
        context.setFieldValue("creditScore", 750);
        context.setFieldValue("isActive", true);
        Boolean result1 = rule.evaluate(context);
        System.out.println("Eligible Customer: " + result1); // true
        
        // Test Case 2: One condition fails (low credit score)
        context.setFieldValue("age", 25);
        context.setFieldValue("creditScore", 650);
        context.setFieldValue("isActive", true);
        Boolean result2 = rule.evaluate(context);
        System.out.println("Low Credit Score: " + result2); // false
        
        // Test Case 3: Inactive customer
        context.setFieldValue("age", 25);
        context.setFieldValue("creditScore", 750);
        context.setFieldValue("isActive", false);
        Boolean result3 = rule.evaluate(context);
        System.out.println("Inactive Customer: " + result3); // false
        
        System.out.println();
    }
    
    /**
     * Example 3: Premium Member Check
     * Rule: isPremium == true OR loyaltyPoints >= 1000
     */
    private static void example3_PremiumMemberCheck(BooleanRuleImpl rule) {
        System.out.println("=== Example 3: Premium Member Check (OR logic) ===");
        
        // Create context
        BooleanRuleContext context = new BooleanRuleContext();
        
        // Define conditions with OR logic
        List<Condition> conditions = Arrays.asList(
            new Condition("isPremium", "==", true, "boolean"),
            new Condition("loyaltyPoints", ">=", 1000, "number")
        );
        context.setConditions(conditions);
        context.setLogic("OR");
        
        // Test Case 1: Premium member (even with low points)
        context.setFieldValue("isPremium", true);
        context.setFieldValue("loyaltyPoints", 100);
        Boolean result1 = rule.evaluate(context);
        System.out.println("Premium Member: " + result1); // true
        
        // Test Case 2: Not premium but high loyalty points
        context.setFieldValue("isPremium", false);
        context.setFieldValue("loyaltyPoints", 1500);
        Boolean result2 = rule.evaluate(context);
        System.out.println("High Loyalty Points: " + result2); // true
        
        // Test Case 3: Neither premium nor high points
        context.setFieldValue("isPremium", false);
        context.setFieldValue("loyaltyPoints", 500);
        Boolean result3 = rule.evaluate(context);
        System.out.println("Regular Member: " + result3); // false
        
        System.out.println();
    }
    
    /**
     * Example 4: Mixed Types - String, Number, Boolean
     * Rule: country == "USA" AND age >= 21 AND hasLicense == true
     */
    private static void example4_MixedTypes(BooleanRuleImpl rule) {
        System.out.println("=== Example 4: Mixed Value Types ===");
        
        // Create context
        BooleanRuleContext context = new BooleanRuleContext();
        
        // Define conditions with different types
        List<Condition> conditions = Arrays.asList(
            new Condition("country", "==", "USA", "string"),
            new Condition("age", ">=", 21, "number"),
            new Condition("hasLicense", "==", true, "boolean")
        );
        context.setConditions(conditions);
        context.setLogic("AND");
        
        // Test Case 1: All conditions pass
        context.setFieldValue("country", "USA");
        context.setFieldValue("age", 25);
        context.setFieldValue("hasLicense", true);
        Boolean result1 = rule.evaluate(context);
        System.out.println("Eligible US Driver: " + result1); // true
        
        // Test Case 2: Wrong country
        context.setFieldValue("country", "Canada");
        context.setFieldValue("age", 25);
        context.setFieldValue("hasLicense", true);
        Boolean result2 = rule.evaluate(context);
        System.out.println("Non-US Driver: " + result2); // false
        
        // Test Case 3: Too young
        context.setFieldValue("country", "USA");
        context.setFieldValue("age", 18);
        context.setFieldValue("hasLicense", true);
        Boolean result3 = rule.evaluate(context);
        System.out.println("Underage Driver: " + result3); // false
        
        System.out.println();
    }
    
    /**
     * Example 5: Generating Rule JSON
     */
    public static void example5_GenerateRuleJson(BooleanRuleImpl rule) {
        System.out.println("=== Example 5: Generate Rule JSON ===");
        
        // Create context with conditions
        BooleanRuleContext context = new BooleanRuleContext();
        List<Condition> conditions = Arrays.asList(
            new Condition("age", ">=", 18, "number"),
            new Condition("creditScore", ">=", 700, "number"),
            new Condition("isActive", "==", true, "boolean")
        );
        context.setConditions(conditions);
        context.setLogic("AND");
        
        // Generate JSON
        String json = rule.prepareRuleJson(context);
        System.out.println("Generated Rule JSON:");
        System.out.println(json);
        
        /*
         * Output:
         * {
         *   "type": "rule",
         *   "returnType": "boolean",
         *   "logic": "AND",
         *   "conditions": [
         *     {
         *       "field": "age",
         *       "operator": ">=",
         *       "value": 18,
         *       "valueType": "number"
         *     },
         *     {
         *       "field": "creditScore",
         *       "operator": ">=",
         *       "value": 700,
         *       "valueType": "number"
         *     },
         *     {
         *       "field": "isActive",
         *       "operator": "==",
         *       "value": true,
         *       "valueType": "boolean"
         *     }
         *   ]
         * }
         */
    }
}
