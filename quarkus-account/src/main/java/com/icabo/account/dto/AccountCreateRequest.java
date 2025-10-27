package com.icabo.account.dto;

import java.time.LocalDate;
import java.util.List;

public class AccountCreateRequest {
    private String accountType;
    private String accountStatus;
    private String accountHolderName;
    private String ruleName;
    private String type;
    private LocalDate effectiveDate;
    private List<RuleInput> rules;

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(String accountStatus) {
        this.accountStatus = accountStatus;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public void setAccountHolderName(String accountHolderName) {
        this.accountHolderName = accountHolderName;
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public LocalDate getEffectiveDate() {
        return effectiveDate;
    }

    public void setEffectiveDate(LocalDate effectiveDate) {
        this.effectiveDate = effectiveDate;
    }

    public List<RuleInput> getRules() {
        return rules;
    }

    public void setRules(List<RuleInput> rules) {
        this.rules = rules;
    }
}
