package com.icabo.account.service;

import com.icabo.account.dto.AccountCreateRequest;
import com.icabo.account.dto.RuleInput;
import com.icabo.account.entity.Account;
import com.icabo.account.entity.AccountRule;
import com.icabo.account.repository.AccountRepository;
import com.icabo.account.repository.AccountRuleRepository;
import com.icabo.rules.Rule;
import com.icabo.rules.RuleType;
import com.icabo.rules.context.DateRuleContext;
import com.icabo.rules.qualifiers.RuleTypeQualifierLiteral;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;


import com.icabo.rules.engine.RuleEngine;
// Removed JsonNodeConverter usage; relying on Hibernate JSON mapping

import java.time.LocalDate;
import java.util.List;


@ApplicationScoped
public class AccountService {
    @Inject
    @Any
    Instance<Rule<?, ?>> ruleInstances;

    @Inject
    RuleEngine engine;

    @Inject
    ObjectMapper objectMapper;

    @Inject
    AccountRepository accountRepository;

    @Inject
    AccountRuleRepository accountRuleRepository;

    @Transactional
    public Account createAccount(AccountCreateRequest request) {
        // Prepare context for rule engine
        DateRuleContext ctx = new DateRuleContext();
        ctx.setEffectiveDate(request.getEffectiveDate()!=null ? request.getEffectiveDate():null);
        RuleType ruleType = RuleType.valueOf(request.getType().toUpperCase());
        List<RuleInput> rules = request.getRules();
        ctx.setDurationTypes(rules.stream().map(RuleInput::getDurationType).toList());
        ctx.setDurationValues(rules.stream().map(RuleInput::getDurationValue).toList());
        
    @SuppressWarnings("unchecked")
    Rule<DateRuleContext, ?> rule = (Rule<DateRuleContext, ?>) ruleInstances.select(new RuleTypeQualifierLiteral(ruleType)).get();
    // Evaluate to get output (maturity date) using existing canonical method
    // JsonNode evaluation = engine.evaluateCanonical(request.getRuleName(), ruleType, rule, ctx);
    // JsonNode outputVal = evaluation.path("output").path("value");
    // LocalDate maturityDate = outputVal.isTextual() ? LocalDate.parse(outputVal.asText()) : null;

    LocalDate maturityDate = (LocalDate) engine.executeRule(rule, ctx);

    // Build simplified rule definition JSON (without evaluation metadata) for persistence
    JsonNode ruleDataNode = engine.buildRuleDefinitionJson(ruleType, ctx);
    System.out.println("Calculated Maturity Date: " + maturityDate);

        // Create and persist Account
        Account account = new Account(request.getAccountType(), request.getAccountStatus(), request.getAccountHolderName());
        accountRepository.persist(account);


        // Create and persist AccountRule
        AccountRule accountRule = new AccountRule();
        accountRule.setAccountId(account.getId());
        accountRule.setRuleType(request.getType());
        accountRule.setRuleName(request.getRuleName());
        accountRule.setRuleData(ruleDataNode);
        accountRule.setRuleEffectiveDate(request.getEffectiveDate()!=null ? request.getEffectiveDate():LocalDate.now());
        accountRuleRepository.persist(accountRule);

        return account;
    }


    public Account getAccountById(long id) {
        return accountRepository.findById(id);
    }


}
