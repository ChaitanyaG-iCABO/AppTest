package com.icabo.rules.context;

/**
 * Context for GL Code lookup rules.
 * Contains transaction attributes for matching against GL_RULE_Config.
 */
public class GLRuleContext extends RuleContext implements RuleDefinitionRenderable {
    private String financialOperationType;
    private String productType;
    private String productCode;
    private String paymentType;
    private String currency;
    private String balanceType;

    public String getFinancialOperationType() {
        return financialOperationType;
    }

    public void setFinancialOperationType(String financialOperationType) {
        this.financialOperationType = financialOperationType;
    }

    public String getProductType() {
        return productType;
    }

    public void setProductType(String productType) {
        this.productType = productType;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(String paymentType) {
        this.paymentType = paymentType;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getBalanceType() {
        return balanceType;
    }

    public void setBalanceType(String balanceType) {
        this.balanceType = balanceType;
    }

    @Override
    public void renderDefinition(com.fasterxml.jackson.databind.node.ObjectNode root, com.fasterxml.jackson.databind.ObjectMapper mapper) {
        // For GL lookup, the definition is simply the lookup criteria
        if (financialOperationType != null) root.put("financialOperationType", financialOperationType);
        if (productType != null) root.put("productType", productType);
        if (productCode != null) root.put("productCode", productCode);
        if (paymentType != null) root.put("paymentType", paymentType);
        if (currency != null) root.put("currency", currency);
        if (balanceType != null) root.put("balanceType", balanceType);
    }
}
