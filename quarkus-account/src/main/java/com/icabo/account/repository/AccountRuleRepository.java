package com.icabo.account.repository;


import com.icabo.account.entity.AccountRule;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class AccountRuleRepository implements PanacheRepository<AccountRule> {
    // you can add custom queries here later
}