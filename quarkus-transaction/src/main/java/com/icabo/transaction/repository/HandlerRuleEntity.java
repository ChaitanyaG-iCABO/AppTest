package com.icabo.transaction.repository;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;

/**
 * Entity for handler_rule_config table.
 * Stores handler implementations with their qualifiers.
 * NULL qualifiers represent default/fallback handlers.
 */
@Entity
@Table(name = "handler_rule_config")
public class HandlerRuleEntity extends PanacheEntityBase {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    
    @Column(name = "interface_name", nullable = false)
    public String interfaceName;
    
    @Column(name = "impl_name", nullable = false)
    public String implName;
    
    @Column(name = "product_type")
    public String productType; // NULL = default for all product types
    
    @Column(name = "type")
    public String type; // NULL = default for all types
    
    @Column(name = "subtype")
    public String subtype; // NULL = default for all subtypes
    
    @Column(name = "accountorgunit")
    public String accountorgunit; // NULL = default for all org units
    
    @Override
    public String toString() {
        return "HandlerRule{" +
                "interfaceName='" + interfaceName + '\'' +
                ", implName='" + implName + '\'' +
                ", productType='" + productType + '\'' +
                ", type='" + type + '\'' +
                ", subtype='" + subtype + '\'' +
                ", accountorgunit='" + accountorgunit + '\'' +
                '}';
    }
}
