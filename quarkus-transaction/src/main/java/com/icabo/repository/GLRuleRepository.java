package com.icabo.repository;

import jakarta.enterprise.context.ApplicationScoped;

import com.icabo.entity.GlRule;

import io.quarkus.hibernate.orm.panache.PanacheRepository;

@ApplicationScoped
public class GLRuleRepository implements PanacheRepository<GlRule> {
    // Panache gives you findById, listAll, persist, etc.
}