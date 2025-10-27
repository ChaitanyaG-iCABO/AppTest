package com.icabo.rules.entity;

/**
 * GL Rule lookup request with 6 attributes.
 * Used internally by the rule-engine's GlRuleResolver.
 */
public class GlRuleRequest {
    public String financialOperationType;
    public String productType;
    public String productCode;
    public String paymentType;
    public String currency;
    public String balanceType;

    public GlRuleRequest() {}

    public GlRuleRequest(String financialOperationType, String productType, String productCode,
                         String paymentType, String currency, String balanceType) {
        this.financialOperationType = financialOperationType;
        this.productType = productType;
        this.productCode = productCode;
        this.paymentType = paymentType;
        this.currency = currency;
        this.balanceType = balanceType;
    }

    @Override
    public String toString() {
        return "GlRuleRequest{" +
                "financialOperationType='" + financialOperationType + '\'' +
                ", productType='" + productType + '\'' +
                ", productCode='" + productCode + '\'' +
                ", paymentType='" + paymentType + '\'' +
                ", currency='" + currency + '\'' +
                ", balanceType='" + balanceType + '\'' +
                '}';
    }
}
