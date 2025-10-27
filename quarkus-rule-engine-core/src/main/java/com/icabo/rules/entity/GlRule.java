package com.icabo.rules.entity;

/**
 * GL Rule entity - supports wildcard matching (NULL = any value).
 * Specificity = count of non-null attributes (higher = more specific).
 * 
 * This is a POJO used by the rule-engine for evaluation logic.
 * The transaction app has a JPA entity that maps to this structure.
 */
public class GlRule {

    public Long id;
    public String financialOperationType;
    public String productType;
    public String productCode;
    public String paymentType;
    public String currency;
    public String balanceType;
    public String glCode;

    /**
     * Compute specificity: how many non-null attributes this rule has.
     * Higher = more specific = higher priority.
     */
    public int getSpecificity() {
        int count = 0;
        if (financialOperationType != null && !financialOperationType.isEmpty()) count++;
        if (productType != null && !productType.isEmpty()) count++;
        if (productCode != null && !productCode.isEmpty()) count++;
        if (paymentType != null && !paymentType.isEmpty()) count++;
        if (currency != null && !currency.isEmpty()) count++;
        if (balanceType != null && !balanceType.isEmpty()) count++;
        return count;
    }

    @Override
    public String toString() {
        return "GlRule{" +
                "id=" + id +
                ", financialOperationType='" + financialOperationType + '\'' +
                ", productType='" + productType + '\'' +
                ", productCode='" + productCode + '\'' +
                ", paymentType='" + paymentType + '\'' +
                ", currency='" + currency + '\'' +
                ", balanceType='" + balanceType + '\'' +
                ", glCode='" + glCode + '\'' +
                ", specificity=" + getSpecificity() +
                '}';
    }
}
