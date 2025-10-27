package com.icabo.service;

import com.icabo.rules.Rule;
import com.icabo.rules.RuleType;
import com.icabo.rules.qualifiers.RuleTypeQualifierLiteral;
import com.icabo.rules.context.GLRuleContext;
import com.icabo.rules.engine.RuleEngine;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

/**
 * Service for interacting with the Rule Engine to resolve GL codes.
 * This service uses CDI to inject the GL rule and execute it via the rule engine.
 * 
 * The rule-engine contains the tree-based resolution algorithm.
 * The transaction app provides the GL_RULE data via GLRuleRepositoryImpl.
 */
@ApplicationScoped
public class GLRuleService {

    private static final Logger LOG = Logger.getLogger(GLRuleService.class);

    @Inject
    RuleEngine ruleEngine;

    @Inject
    ObjectMapper objectMapper;

    @Inject
    Instance<Rule<?, ?>> ruleInstances;

    /**
     * Resolve GL code for a transaction using the rule engine.
     * 
     * @param financialOperationType Financial operation type
     * @param productType Product type
     * @param productCode Product code
     * @param paymentType Payment type
     * @param currency Currency code
     * @param balanceType Balance type
     * @return GL code (e.g., "GL001", "GL002", "SUSPENCE")
     */
    @SuppressWarnings("unchecked")
    public String resolveGLCode(String financialOperationType, String productType,
                                String productCode, String paymentType,
                                String currency, String balanceType) {
        
        LOG.infof("Resolving GL code via rule engine: financialOp=%s, productType=%s, productCode=%s, paymentType=%s, currency=%s, balanceType=%s",
                  financialOperationType, productType, productCode, paymentType, currency, balanceType);

        try {
            // Build GL context
            GLRuleContext context = new GLRuleContext();
            context.setFinancialOperationType(financialOperationType);
            context.setProductType(productType);
            context.setProductCode(productCode);
            context.setPaymentType(paymentType);
            context.setCurrency(currency);
            context.setBalanceType(balanceType);

            // Get the GL_LOOKUP rule via CDI
            Rule<GLRuleContext, String> glRule = (Rule<GLRuleContext, String>) 
                ruleInstances.select(new RuleTypeQualifierLiteral(RuleType.GL_LOOKUP)).get();

            // Execute the rule (which will delegate to GLResolverServiceImpl)
            String glCode = ruleEngine.executeRule(glRule, context);

            LOG.infof("Resolved GL code: %s", glCode);
            return glCode;

        } catch (Exception e) {
            LOG.error("Error resolving GL code via rule engine", e);
            return "SUSPENCE"; // Fallback to suspense GL on error
        }
    }

    /**
     * Get GL code definition JSON (compact format) for storage.
     * 
     * @param financialOperationType Financial operation type
     * @param productType Product type
     * @param productCode Product code
     * @param paymentType Payment type
     * @param currency Currency code
     * @param balanceType Balance type
     * @return JSON representation of the GL lookup rule
     */
    public JsonNode getGLRuleDefinition(String financialOperationType, String productType,
                                        String productCode, String paymentType,
                                        String currency, String balanceType) {
        
        LOG.info("Getting GL rule definition JSON");
        
        try {
            // Build GL context
            GLRuleContext context = new GLRuleContext();
            context.setFinancialOperationType(financialOperationType);
            context.setProductType(productType);
            context.setProductCode(productCode);
            context.setPaymentType(paymentType);
            context.setCurrency(currency);
            context.setBalanceType(balanceType);

            // Use the rule engine to build the definition JSON (compact format)
            return ruleEngine.buildRuleDefinitionJson(RuleType.GL_LOOKUP, context);

        } catch (Exception e) {
            LOG.error("Error building GL rule definition JSON", e);
            return objectMapper.createObjectNode(); // Return empty object on error
        }
    }
}
