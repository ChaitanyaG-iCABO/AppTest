package com.icabo.service;

import com.icabo.rules.Impl.DecisionTreeImpl;
import com.icabo.rules.entity.DecisionTreeContext;
import com.icabo.rules.entity.DecisionTreeResult;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

/**
 * Service for resolving GL codes using DecisionTree rule engine.
 * 
 * This replaces the deprecated GL_LOOKUP approach with the new DecisionTree-based solution.
 * 
 * Performance: ~1-2ms per lookup (vs 70-130ms with GL_LOOKUP)
 * - Tree is loaded once at startup and cached in memory
 * - Uses EXACT_MATCH strategy requiring all 5 levels
 * - No database query per transaction
 * 
 * Tree Structure (5 levels):
 *   Level 0: ProductCode (3000, 3500, 4000)
 *   Level 1: ProductType (TermDeposit, Savings)
 *   Level 2: FinancialOperationType (Clearing, Transfer, Cash)
 *   Level 3: Currency (USD, NZ)
 *   Level 4: BalanceType (PrincipalBalance, LedgerBalance)
 *   Leaf: GlCode (CD001, CD002, GL001, GL002, etc.)
 * 
 * @see com.icabo.repository.GLDecisionTreeRepository
 */
@ApplicationScoped
public class GLDecisionTreeService {

    private static final Logger LOG = Logger.getLogger(GLDecisionTreeService.class);
    
    private static final String GL_TREE_NAME = "GL_ACCOUNT_MAPPING";

    @Inject
    DecisionTreeImpl decisionTreeImpl;

    /**
     * Resolve GL code for a transaction using DecisionTree.
     * 
     * All 5 parameters are required for EXACT_MATCH:
     * - ProductCode (e.g., "3500", "3000", "4000")
     * - ProductType (e.g., "TermDeposit", "Savings")
     * - FinancialOperationType (e.g., "Clearing", "Transfer", "Cash")
     * - Currency (e.g., "USD", "NZ")
     * - BalanceType (e.g., "PrincipalBalance", "LedgerBalance")
     * 
     * @param productCode Product code
     * @param productType Product type
     * @param financialOperationType Financial operation type
     * @param currency Currency code
     * @param balanceType Balance type
     * @return GL code (e.g., "CD001", "GL002") or "SUSPENSE" if not found
     */
    public String resolveGLCode(String productCode, String productType, 
                                String financialOperationType, String currency, 
                                String balanceType) {
        
        LOG.infof("Resolving GL code via DecisionTree: productCode=%s, productType=%s, financialOp=%s, currency=%s, balanceType=%s",
                  productCode, productType, financialOperationType, currency, balanceType);

        try {
            // Build DecisionTree context with EXACT_MATCH strategy
            DecisionTreeContext context = new DecisionTreeContext();
            context.setTreeName(GL_TREE_NAME);
            context.setMatchingStrategy(DecisionTreeContext.MatchingStrategy.EXACT_MATCH);
            
            // Add all 5 levels of input values (order doesn't matter for EXACT_MATCH)
            context.addInputValue("ProductCode", productCode);
            context.addInputValue("ProductType", productType);
            context.addInputValue("FinancialOperationType", financialOperationType);
            context.addInputValue("Currency", currency);
            context.addInputValue("BalanceType", balanceType);

            // Execute the DecisionTree evaluation
            DecisionTreeResult result = decisionTreeImpl.evaluate(context);

            if (result.isSuccess() && result.getValue() != null) {
                String glCode = result.getValue().toString();
                LOG.infof("✓ GL code resolved: %s (matchType=%s, path=%s, depth=%d)", 
                         glCode, result.getMatchType(), result.getPathString(), result.getMatchedDepth());
                return glCode;
            } else {
                LOG.warnf("✗ No GL code found for inputs: productCode=%s, productType=%s, financialOp=%s, currency=%s, balanceType=%s. Error: %s",
                         productCode, productType, financialOperationType, currency, balanceType, result.getErrorMessage());
                return "SUSPENSE"; // Fallback to suspense account
            }

        } catch (Exception e) {
            LOG.error("Error resolving GL code via DecisionTree", e);
            return "SUSPENSE"; // Fallback to suspense account on error
        }
    }

    /**
     * Get detailed GL resolution result for debugging/auditing.
     * Uses BEST_MATCH strategy to support partial matching.
     * 
     * Returns the full DecisionTreeResult with match type, path, and depth.
     */
    public DecisionTreeResult resolveGLCodeDetailed(String productCode, String productType,
                                                     String financialOperationType, String currency,
                                                     String balanceType) {
        
        LOG.info("Resolving GL code with detailed result using BEST_MATCH strategy");
        
        try {
            DecisionTreeContext context = new DecisionTreeContext();
            context.setTreeName(GL_TREE_NAME);
            context.setMatchingStrategy(DecisionTreeContext.MatchingStrategy.BEST_MATCH);
            
            context.addInputValue("ProductCode", productCode);
            context.addInputValue("ProductType", productType);
            context.addInputValue("FinancialOperationType", financialOperationType);
            context.addInputValue("Currency", currency);
            context.addInputValue("BalanceType", balanceType);

            return decisionTreeImpl.evaluate(context);

        } catch (Exception e) {
            LOG.error("Error resolving GL code with detailed result", e);
            return DecisionTreeResult.failure("Exception: " + e.getMessage());
        }
    }
}
