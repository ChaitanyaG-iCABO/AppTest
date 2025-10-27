package com.icabo.account.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import com.fasterxml.jackson.databind.JsonNode;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;

@Entity
@Table(name = "account_rule")
public class AccountRule extends PanacheEntityBase{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long ruleId;

    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Column(name = "rule_type", nullable = false)
    private String ruleType;

    @Column(name = "rule_name", nullable = false)
    private String ruleName;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "rule_data", columnDefinition = "jsonb")
    private JsonNode ruleData;

    @Column(name = "rule_effective_date", nullable = false)
    private LocalDate ruleEffectiveDate;

    public Long getRuleId() {
        return ruleId;
    }

    public void setRuleId(Long ruleId) {
        this.ruleId = ruleId;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public String getRuleType() {
        return ruleType;
    }

    public void setRuleType(String ruleType) {
        this.ruleType = ruleType;
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public JsonNode getRuleData() { return ruleData; }
    public void setRuleData(JsonNode ruleData) { this.ruleData = ruleData; }

    public LocalDate getRuleEffectiveDate() {
        return ruleEffectiveDate;
    }

    public void setRuleEffectiveDate(LocalDate ruleEffectiveDate) {
        this.ruleEffectiveDate = ruleEffectiveDate;
    }


}
