package com.icabo.account.entity;


import io.smallrye.common.constraint.NotNull;
import jakarta.persistence.*;


@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "account_type", nullable = false)
    private String accountType;

    @NotNull
    @Column(name = "account_status", nullable = false)
    private String accountStatus;

    @NotNull
    @Column(name = "account_holder_name", nullable = false)
    private String accountHolderName;

    // Constructors
    public Account() {}

    public Account(String accountType, String accountStatus, String accountHolderName) {
        this.accountType = accountType;
        this.accountStatus = accountStatus;
        this.accountHolderName = accountHolderName;
          }

    // Getters and setters
    public Long getId() {
        return id;
    }

    // no setId (generated) but you can add if needed
    public void setId(Long id) {
        this.id = id;
    }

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

}