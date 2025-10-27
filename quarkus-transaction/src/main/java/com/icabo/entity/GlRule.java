package com.icabo.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * GL Rule entity - supports wildcard matching (NULL = any value).
 * Specificity = count of non-null attributes (higher = more specific).
 */
@Entity
@Table(name = "gl_rule_config")
public class GlRule extends PanacheEntity {

    @Column(name = "financial_operation_type", length = 50)
    public String financialOperationType;

    @Column(name = "product_type", length = 50)
    public String productType;

    @Column(name = "product_code", length = 50)
    public String productCode;

    @Column(name = "currency", length = 10)
    public String currency;

    @Column(name = "balance_type", length = 50)
    public String balanceType;

    @Column(name = "gl_code", nullable = false, length = 50)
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
                ", currency='" + currency + '\'' +
                ", balanceType='" + balanceType + '\'' +
                ", glCode='" + glCode + '\'' +
                ", specificity=" + getSpecificity() +
                '}';
    }
}
