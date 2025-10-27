package com.icabo.repository;

import com.icabo.entity.GlRule;
import com.icabo.rules.repository.RuleDataRepository;
import com.icabo.rules.RuleType;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implementation of RuleDataRepository that provides data access to GL_RULE table.
 * Uses GLRuleRepository (Panache) for database access and converts JPA entities to POJOs for the rule-engine.
 */
@ApplicationScoped
public class GLRuleRepositoryImpl implements RuleDataRepository {

    private static final Logger LOG = Logger.getLogger(GLRuleRepositoryImpl.class);

    @Inject
    GLRuleRepository glRuleRepository;

    @Override
    @SuppressWarnings("unchecked")
    public <T> List<T> findAllByType(String ruleType, Class<T> dataClass) {
        // Only handle GL_LOOKUP type in this repository
        if (!RuleType.GL_LOOKUP.name().equals(ruleType)) {
            LOG.warnf("Unsupported rule type: %s", ruleType);
            return Collections.emptyList();
        }

        LOG.info("Loading GL rules from database...");
        
        // Load JPA entities using Panache repository
        List<GlRule> jpaEntities = glRuleRepository.listAll();
        
        // Convert to POJOs for rule-engine
        List<com.icabo.rules.entity.GlRule> pojos = jpaEntities.stream()
            .map(this::convertToPojo)
            .collect(Collectors.toList());
        
        return (List<T>) pojos;
    }

    @Override
    public void reload(String ruleType) {
        if (RuleType.GL_LOOKUP.name().equals(ruleType)) {
            LOG.info("Reload called for GL_LOOKUP - rule-engine will rebuild tree on next findAllByType()");
        }
        // No-op here - the resolver will call findAllByType() to reload
    }

    @Override
    public Map<String, Object> getRuleJsonByName(String ruleName) {
        LOG.infof("Fetching GL rule by name: %s", ruleName);
        
        // Find the GL rule by ID (using ruleName as the identifier)
        GlRule jpaEntity = glRuleRepository.findById(Long.parseLong(ruleName));
        if (jpaEntity == null) {
            LOG.warnf("GL rule not found: %s", ruleName);
            return null;
        }
        
        // Convert to JSON-compatible map
        Map<String, Object> ruleJson = new HashMap<>();
        ruleJson.put("type", RuleType.GL_LOOKUP.name());
        ruleJson.put("financialOperationType", jpaEntity.financialOperationType);
        ruleJson.put("productType", jpaEntity.productType);
        ruleJson.put("productCode", jpaEntity.productCode);
        ruleJson.put("currency", jpaEntity.currency);
        ruleJson.put("balanceType", jpaEntity.balanceType);
        
        return ruleJson;
    }

    @Override
    public boolean supports(String ruleType) {
        return RuleType.GL_LOOKUP.name().equals(ruleType);
    }

    /**
     * Convert JPA entity to POJO for rule-engine.
     */
    private com.icabo.rules.entity.GlRule convertToPojo(GlRule jpaEntity) {
        com.icabo.rules.entity.GlRule pojo = new com.icabo.rules.entity.GlRule();
        pojo.id = jpaEntity.id;
        pojo.financialOperationType = jpaEntity.financialOperationType;
        pojo.productType = jpaEntity.productType;
        pojo.productCode = jpaEntity.productCode;
        pojo.currency = jpaEntity.currency;
        pojo.balanceType = jpaEntity.balanceType;
        pojo.glCode = jpaEntity.glCode;
        return pojo;
    }
}

