package com.icabo.repository;

import jakarta.enterprise.context.ApplicationScoped;

import com.icabo.entity.Transaction;

import io.quarkus.hibernate.orm.panache.PanacheRepository;

@ApplicationScoped
public class TransactionRepository implements PanacheRepository<Transaction> {
    // Panache gives you findById, listAll, persist, etc.
}