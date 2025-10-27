package com.icabo.rules.examples;

import com.icabo.rules.Impl.RuleSetImpl;
import com.icabo.rules.context.RuleSetContext;
import com.icabo.rules.entity.RuleReference;
import com.icabo.rules.entity.RuleSetResult;

import java.time.LocalDate;
import java.util.Map;

/**
 * Comprehensive examples demonstrating RuleSet usage.
 * 
 * This class shows:
 * 1. Homogeneous RuleSets (boolean AND/OR)
 * 2. Heterogeneous RuleSets (context)
 * 3. Rule parameters
 * 4. Shared vs rule-specific values
 */
public class RuleSetExamples {

    private RuleSetImpl ruleSetImpl;

    public RuleSetExamples(RuleSetImpl ruleSetImpl) {
        this.ruleSetImpl = ruleSetImpl;
    }

    /**
     * Example 1: Loan Eligibility Check
     * 
     * Homogeneous RuleSet with AND logic.
     * All rules must return true for loan approval.
     * 
     * Rules evaluated:
     * - CheckAge: age >= 18
     * - CheckCreditScore: creditScore >= 650
     * - CheckEmploymentStatus: employmentStatus == "FULL_TIME"
     */
    public void loanEligibilityExample() {
        System.out.println("\n=== Example 1: Loan Eligibility (AND Logic) ===\n");

        // Create context
        RuleSetContext context = new RuleSetContext();
        context.setName("LoanEligibility");
        context.setReturnType("boolean");
        context.setLogic("AND");

        // Add rule references
        context.addRule("CheckAge");
        context.addRule("CheckCreditScore");
        context.addRule("CheckEmploymentStatus");

        // Add shared field values (available to all rules)
        context.addSharedFieldValue("age", 30);
        context.addSharedFieldValue("creditScore", 720);
        context.addSharedFieldValue("employmentStatus", "FULL_TIME");

        // Evaluate
        RuleSetResult result = ruleSetImpl.evaluate(context);

        // Get results
        Boolean isEligible = (Boolean) result.getAggregatedResult();
        Boolean ageCheck = (Boolean) result.getResult("CheckAge");
        Boolean creditCheck = (Boolean) result.getResult("CheckCreditScore");
        Boolean employmentCheck = (Boolean) result.getResult("CheckEmploymentStatus");

        System.out.println("Loan Eligible: " + isEligible);
        System.out.println("Age Check: " + ageCheck);
        System.out.println("Credit Check: " + creditCheck);
        System.out.println("Employment Check: " + employmentCheck);
    }

    /**
     * Example 2: Premium Customer Check
     * 
     * Homogeneous RuleSet with OR logic.
     * Customer is premium if ANY condition is true.
     * 
     * Rules evaluated:
     * - HighBalance: balance >= 100000
     * - LongTermCustomer: customerSince <= 5 years ago
     * - GoldCardHolder: cardType == "GOLD"
     */
    public void premiumCustomerExample() {
        System.out.println("\n=== Example 2: Premium Customer (OR Logic) ===\n");

        // Create context
        RuleSetContext context = new RuleSetContext();
        context.setName("PremiumCustomerCheck");
        context.setReturnType("boolean");
        context.setLogic("OR");

        // Add rule references
        context.addRule("HighBalance");
        context.addRule("LongTermCustomer");
        context.addRule("GoldCardHolder");

        // Add shared field values
        context.addSharedFieldValue("balance", 50000);  // Not high enough
        context.addSharedFieldValue("customerSince", LocalDate.of(2018, 1, 1));  // Long term!
        context.addSharedFieldValue("cardType", "SILVER");  // Not gold

        // Evaluate
        RuleSetResult result = ruleSetImpl.evaluate(context);

        // Get results
        Boolean isPremium = (Boolean) result.getAggregatedResult();
        Boolean balanceCheck = (Boolean) result.getResult("HighBalance");
        Boolean longTermCheck = (Boolean) result.getResult("LongTermCustomer");
        Boolean cardCheck = (Boolean) result.getResult("GoldCardHolder");

        System.out.println("Premium Customer: " + isPremium);
        System.out.println("High Balance: " + balanceCheck);
        System.out.println("Long Term: " + longTermCheck);
        System.out.println("Gold Card: " + cardCheck);
    }

    /**
     * Example 3: Customer Profile Collection
     * 
     * Heterogeneous RuleSet returning context.
     * Collects different types of data about customer.
     * 
     * Rules evaluated:
     * - IsCustomerActive (boolean)
     * - CalculateMaturityDate (LocalDate)
     * - GetAccountBalance (double)
     * - GetInterestGLCode (String)
     */
    public void customerProfileExample() {
        System.out.println("\n=== Example 3: Customer Profile (Heterogeneous) ===\n");

        // Create context
        RuleSetContext context = new RuleSetContext();
        context.setName("CustomerProfile");
        context.setReturnType("context");
        context.setLogic("none");

        // Add rule references
        context.addRule("IsCustomerActive");
        context.addRule("CalculateMaturityDate");
        context.addRule("GetAccountBalance");
        context.addRule("GetInterestGLCode");

        // Add shared field values
        context.addSharedFieldValue("customerId", "C12345");
        context.addSharedFieldValue("accountOpeningDate", LocalDate.of(2022, 1, 15));

        // Add rule-specific values
        context.addRuleSpecificValue("GetAccountBalance", "accountType", "TERM_DEPOSIT");
        context.addRuleSpecificValue("GetInterestGLCode", "productType", "TERM_DEPOSIT");
        context.addRuleSpecificValue("GetInterestGLCode", "currency", "USD");

        // Evaluate
        RuleSetResult result = ruleSetImpl.evaluate(context);

        // Access different types of results
        Boolean isActive = (Boolean) result.getResult("IsCustomerActive");
        LocalDate maturityDate = (LocalDate) result.getResult("CalculateMaturityDate");
        Double balance = (Double) result.getResult("GetAccountBalance");
        String glCode = (String) result.getResult("GetInterestGLCode");

        System.out.println("Customer Active: " + isActive);
        System.out.println("Maturity Date: " + maturityDate);
        System.out.println("Balance: $" + balance);
        System.out.println("GL Code: " + glCode);
    }

    /**
     * Example 4: Account Validation with Parameters
     * 
     * RuleSet with rule-specific parameters.
     * Parameters allow configurable thresholds without changing rules.
     */
    public void accountValidationWithParametersExample() {
        System.out.println("\n=== Example 4: Account Validation (With Parameters) ===\n");

        // Create context
        RuleSetContext context = new RuleSetContext();
        context.setName("AccountValidation");
        context.setReturnType("boolean");
        context.setLogic("AND");

        // Add rule with parameters
        RuleReference minBalanceRule = new RuleReference("MinimumBalance");
        minBalanceRule.setParams(Map.of(
            "threshold", 1000,
            "accountType", "SAVINGS"
        ));
        context.addRule(minBalanceRule);

        RuleReference ageRule = new RuleReference("AccountAge");
        ageRule.setParams(Map.of("minimumMonths", 6));
        context.addRule(ageRule);

        RuleReference activityRule = new RuleReference("RecentActivity");
        activityRule.setParams(Map.of("daysInactive", 30));
        context.addRule(activityRule);

        // Add shared field values
        context.addSharedFieldValue("balance", 1500);
        context.addSharedFieldValue("accountOpenDate", LocalDate.of(2024, 1, 1));
        context.addSharedFieldValue("lastTransactionDate", LocalDate.now().minusDays(15));

        // Evaluate
        RuleSetResult result = ruleSetImpl.evaluate(context);

        // Get results
        Boolean isValid = (Boolean) result.getAggregatedResult();
        Boolean balanceCheck = (Boolean) result.getResult("MinimumBalance");
        Boolean ageCheck = (Boolean) result.getResult("AccountAge");
        Boolean activityCheck = (Boolean) result.getResult("RecentActivity");

        System.out.println("Account Valid: " + isValid);
        System.out.println("Balance >= 1000: " + balanceCheck);
        System.out.println("Age >= 6 months: " + ageCheck);
        System.out.println("Active within 30 days: " + activityCheck);
    }

    /**
     * Example 5: Runtime Rule Override
     * 
     * Demonstrates overriding rules defined in repository with runtime rules.
     */
    public void runtimeOverrideExample() {
        System.out.println("\n=== Example 5: Runtime Rule Override ===\n");

        // Start with repository-defined ruleSet name
        String ruleSetName = "StandardLoanEligibility";

        // Create runtime context that overrides rules
        RuleSetContext runtimeContext = new RuleSetContext();
        
        // Override: Use premium customer rules instead of standard
        runtimeContext.addRule("PremiumAgeCheck");  // Different age threshold
        runtimeContext.addRule("PremiumCreditCheck");  // Different credit threshold
        runtimeContext.addRule("CheckEmploymentStatus");  // Keep this one

        // Add field values
        runtimeContext.addSharedFieldValue("age", 25);
        runtimeContext.addSharedFieldValue("creditScore", 680);
        runtimeContext.addSharedFieldValue("employmentStatus", "FULL_TIME");

        // Evaluate with overridden rules
        RuleSetResult result = ruleSetImpl.evaluateByName(ruleSetName, runtimeContext);

        Boolean isEligible = (Boolean) result.getAggregatedResult();
        System.out.println("Eligible (Premium Rules): " + isEligible);
    }

    /**
     * Example 6: Transaction Processing Workflow
     * 
     * Real-world example: Process a transaction collecting multiple pieces of data.
     */
    public void transactionProcessingExample() {
        System.out.println("\n=== Example 6: Transaction Processing Workflow ===\n");

        // Create context
        RuleSetContext context = new RuleSetContext();
        context.setName("TransactionProcessing");
        context.setReturnType("context");
        context.setLogic("none");

        // Add rules for transaction workflow
        context.addRule("ValidateTransaction");  // boolean
        context.addRule("CalculateFees");  // double
        context.addRule("DetermineDebitGLCode");  // String
        context.addRule("DetermineCreditGLCode");  // String
        context.addRule("CalculateValueDate");  // LocalDate

        // Add transaction data
        context.addSharedFieldValue("transactionType", "WITHDRAWAL");
        context.addSharedFieldValue("amount", 5000.00);
        context.addSharedFieldValue("accountType", "SAVINGS");
        context.addSharedFieldValue("currency", "USD");
        context.addSharedFieldValue("transactionDate", LocalDate.now());

        // Add rule-specific data
        context.addRuleSpecificValue("DetermineDebitGLCode", "balanceType", "PRINCIPAL");
        context.addRuleSpecificValue("DetermineCreditGLCode", "paymentType", "CASH");

        // Evaluate
        RuleSetResult result = ruleSetImpl.evaluate(context);

        // Collect results
        Boolean isValid = (Boolean) result.getResult("ValidateTransaction");
        Double fees = (Double) result.getResult("CalculateFees");
        String debitGL = (String) result.getResult("DetermineDebitGLCode");
        String creditGL = (String) result.getResult("DetermineCreditGLCode");
        LocalDate valueDate = (LocalDate) result.getResult("CalculateValueDate");

        System.out.println("Transaction Valid: " + isValid);
        System.out.println("Fees: $" + fees);
        System.out.println("Debit GL: " + debitGL);
        System.out.println("Credit GL: " + creditGL);
        System.out.println("Value Date: " + valueDate);

        if (isValid) {
            System.out.println("\n✓ Transaction approved and ready for posting");
        } else {
            System.out.println("\n✗ Transaction rejected");
        }
    }

    /**
     * Example 7: Short-Circuit Demonstration
     * 
     * Shows how AND/OR logic stops early when result is determined.
     */
    public void shortCircuitExample() {
        System.out.println("\n=== Example 7: Short-Circuit Optimization ===\n");

        // AND example: Stops at first false
        RuleSetContext andContext = new RuleSetContext();
        andContext.setName("ShortCircuitAND");
        andContext.setReturnType("boolean");
        andContext.setLogic("AND");
        
        andContext.addRule("Rule1");  // Returns true
        andContext.addRule("Rule2");  // Returns false → STOPS HERE
        andContext.addRule("Rule3");  // Not evaluated
        andContext.addRule("Rule4");  // Not evaluated

        andContext.addSharedFieldValue("testValue", 100);

        RuleSetResult andResult = ruleSetImpl.evaluate(andContext);
        System.out.println("AND Result: " + andResult.getAggregatedResult());
        System.out.println("Rules Evaluated: " + andResult.getResults().size());
        
        // OR example: Stops at first true
        RuleSetContext orContext = new RuleSetContext();
        orContext.setName("ShortCircuitOR");
        orContext.setReturnType("boolean");
        orContext.setLogic("OR");
        
        orContext.addRule("Rule1");  // Returns false
        orContext.addRule("Rule2");  // Returns true → STOPS HERE
        orContext.addRule("Rule3");  // Not evaluated
        orContext.addRule("Rule4");  // Not evaluated

        orContext.addSharedFieldValue("testValue", 100);

        RuleSetResult orResult = ruleSetImpl.evaluate(orContext);
        System.out.println("\nOR Result: " + orResult.getAggregatedResult());
        System.out.println("Rules Evaluated: " + orResult.getResults().size());
    }

    /**
     * Generate JSON for all examples
     */
    public void generateJsonExamples() {
        System.out.println("\n=== JSON Format Examples ===\n");

        // Example 1: Loan Eligibility
        RuleSetContext loanContext = new RuleSetContext();
        loanContext.setName("LoanEligibility");
        loanContext.setReturnType("boolean");
        loanContext.setLogic("AND");
        loanContext.addRule("CheckAge");
        loanContext.addRule("CheckCreditScore");
        loanContext.addRule("CheckEmploymentStatus");

        System.out.println("1. Loan Eligibility RuleSet:");
        System.out.println(ruleSetImpl.prepareRuleJson(loanContext));

        // Example 2: Customer Profile
        RuleSetContext profileContext = new RuleSetContext();
        profileContext.setName("CustomerProfile");
        profileContext.setReturnType("context");
        profileContext.setLogic("none");
        profileContext.addRule("IsCustomerActive");
        profileContext.addRule("CalculateMaturityDate");
        profileContext.addRule("GetAccountBalance");

        System.out.println("\n2. Customer Profile RuleSet:");
        System.out.println(ruleSetImpl.prepareRuleJson(profileContext));

        // Example 3: With Parameters
        RuleSetContext paramContext = new RuleSetContext();
        paramContext.setName("AccountValidation");
        paramContext.setReturnType("boolean");
        paramContext.setLogic("AND");
        
        RuleReference minBalance = new RuleReference("MinimumBalance");
        minBalance.setParams(Map.of("threshold", 1000));
        paramContext.addRule(minBalance);

        System.out.println("\n3. RuleSet with Parameters:");
        System.out.println(ruleSetImpl.prepareRuleJson(paramContext));
    }

    /**
     * Main method to run all examples
     */
    public static void main(String[] args) {
        // Note: This requires proper CDI setup in a Quarkus application
        System.out.println("=================================================");
        System.out.println("         RuleSet Examples Demo");
        System.out.println("=================================================");
        
        // In a real application, inject RuleSetImpl via CDI
        // RuleSetExamples examples = new RuleSetExamples(ruleSetImpl);
        
        // Run examples:
        // examples.loanEligibilityExample();
        // examples.premiumCustomerExample();
        // examples.customerProfileExample();
        // examples.accountValidationWithParametersExample();
        // examples.runtimeOverrideExample();
        // examples.transactionProcessingExample();
        // examples.shortCircuitExample();
        // examples.generateJsonExamples();
    }
}
