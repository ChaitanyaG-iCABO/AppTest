package com.icabo.rules.Impl;

import com.icabo.rules.Rule;
import com.icabo.rules.RuleType;
import com.icabo.rules.context.GLRuleContext;
import com.icabo.rules.entity.GlRuleRequest;
import com.icabo.rules.qualifiers.RuleTypeQualifier;
import com.icabo.rules.repository.RuleDataRepository;
import com.icabo.rules.resolver.GlRuleResolver;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

import java.util.Map;

/**
 * GL Code Resolution Rule Implementation.
 * Uses tree-based resolver with specificity matching to find best GL code.
 */
@ApplicationScoped
@RuleTypeQualifier(RuleType.GL_LOOKUP)
public class GLRuleImpl implements Rule<GLRuleContext, String> {

    @Inject
    GlRuleResolver resolver;

    @Inject
    ObjectMapper mapper;

    @Inject
    Instance<RuleDataRepository> ruleDataRepositories;

    @Override
    public String evaluate(GLRuleContext context) {
        if (context == null) {
            throw new IllegalArgumentException("GLRuleContext cannot be null");
        }

        // Convert context to request object for resolver
        GlRuleRequest request = new GlRuleRequest(
            context.getFinancialOperationType(),
            context.getProductType(),
            context.getProductCode(),
            context.getPaymentType(),
            context.getCurrency(),
            context.getBalanceType()
        );

        // Use the tree-based resolver to find the best match
        return resolver.resolve(request);
    }

    @Override
    public String evaluateByName(String ruleName, GLRuleContext runtimeContext) {
        // Find the RuleDataRepository that supports GL_LOOKUP
        RuleDataRepository repository = ruleDataRepositories.stream()
            .filter(repo -> repo.supports(RuleType.GL_LOOKUP.name()))
            .findFirst()
            .orElseThrow(() -> new IllegalStateException(
                "No RuleDataRepository found that supports " + RuleType.GL_LOOKUP + 
                ". The functional app must implement RuleDataRepository interface."
            ));

        // Fetch rule JSON from the app's repository
        Map<String, Object> ruleJson = repository.getRuleJsonByName(ruleName);
        if (ruleJson == null) {
            throw new IllegalArgumentException("Rule not found: " + ruleName);
        }

        // Parse definition from JSON
        @SuppressWarnings("unchecked")
        Map<String, Object> definition = (Map<String, Object>) ruleJson.get("definition");
        if (definition == null) {
            throw new IllegalArgumentException("Rule definition not found for: " + ruleName);
        }

        // Build context from JSON
        GLRuleContext context = new GLRuleContext();
        context.setFinancialOperationType(getStringValue(definition, "financialOperationType"));
        context.setProductType(getStringValue(definition, "productType"));
        context.setProductCode(getStringValue(definition, "productCode"));
        context.setPaymentType(getStringValue(definition, "paymentType"));
        context.setCurrency(getStringValue(definition, "currency"));
        context.setBalanceType(getStringValue(definition, "balanceType"));

        // Merge runtime context if provided
        if (runtimeContext != null) {
            if (runtimeContext.getFinancialOperationType() != null) {
                context.setFinancialOperationType(runtimeContext.getFinancialOperationType());
            }
            if (runtimeContext.getProductType() != null) {
                context.setProductType(runtimeContext.getProductType());
            }
            if (runtimeContext.getProductCode() != null) {
                context.setProductCode(runtimeContext.getProductCode());
            }
            if (runtimeContext.getPaymentType() != null) {
                context.setPaymentType(runtimeContext.getPaymentType());
            }
            if (runtimeContext.getCurrency() != null) {
                context.setCurrency(runtimeContext.getCurrency());
            }
            if (runtimeContext.getBalanceType() != null) {
                context.setBalanceType(runtimeContext.getBalanceType());
            }
        }

        // Evaluate using the standard evaluate method
        return evaluate(context);
    }

    @Override
    public RuleType getRuleType() {
        return RuleType.GL_LOOKUP;
    }

    @Override
    public String prepareRuleJson(GLRuleContext context) {
        try {
            com.fasterxml.jackson.databind.node.ObjectNode json = mapper.createObjectNode();
            json.put("type", "rule");
            json.put("ruleType", RuleType.GL_LOOKUP.name());
            json.put("returnType", "string");
            
            // Create definition object
            com.fasterxml.jackson.databind.node.ObjectNode definition = mapper.createObjectNode();
            definition.put("financialOperationType", context.getFinancialOperationType());
            definition.put("productType", context.getProductType());
            definition.put("productCode", context.getProductCode());
            definition.put("paymentType", context.getPaymentType());
            definition.put("currency", context.getCurrency());
            definition.put("balanceType", context.getBalanceType());
            
            json.set("definition", definition);
            
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(json);
        } catch (Exception e) {
            throw new RuntimeException("Failed to prepare rule JSON", e);
        }
    }

    private String getStringValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : null;
    }
}
