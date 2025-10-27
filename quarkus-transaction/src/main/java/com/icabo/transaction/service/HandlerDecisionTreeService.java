package com.icabo.transaction.service;

import com.icabo.rules.Impl.DecisionTreeImpl;
import com.icabo.rules.entity.DecisionTreeContext;
import com.icabo.rules.entity.DecisionTreeContext.MatchingStrategy;
import com.icabo.rules.entity.DecisionTreeResult;
import com.icabo.transaction.repository.HandlerDecisionTreeRepository;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Service for resolving handler implementations using DecisionTree.
 * Supports NULL qualifiers for wildcard/fallback matching.
 */
@ApplicationScoped
public class HandlerDecisionTreeService {
    
    private static final Logger LOGGER = Logger.getLogger(HandlerDecisionTreeService.class.getName());
    
    private static final String TREE_NAME = "HANDLER_MATCHING";
    
    @Inject
    DecisionTreeImpl decisionTreeImpl;
    
    @Inject
    HandlerDecisionTreeRepository handlerRepository;
    
    @PostConstruct
    public void init() {
        LOGGER.info("HandlerDecisionTreeService initialized");
        // Pre-load the handler tree at startup
        try {
            DecisionTreeContext context = new DecisionTreeContext();
            Map<String, Object> dummyValues = new HashMap<>();
            dummyValues.put("productType", "Checking");
            dummyValues.put("type", "Alert");
            dummyValues.put("subtype", "AccountOpenAlert");
            dummyValues.put("accountorgunit", "OU001");
            context.setInputValues(dummyValues);
            context.setTreeName(TREE_NAME);
            context.setMatchingStrategy(MatchingStrategy.BEST_MATCH);
            
            DecisionTreeResult result = decisionTreeImpl.evaluate(context);
            LOGGER.info("Handler tree pre-loaded successfully. Test result: " + result.getValue());
        } catch (Exception e) {
            LOGGER.warning("Failed to pre-load handler tree: " + e.getMessage());
        }
    }
    
    /**
     * Resolve handler implementation based on qualifiers.
     * Supports NULL qualifiers for fallback matching.
     * 
     * @param productType Product type qualifier (can be NULL)
     * @param type Handler type qualifier (can be NULL)
     * @param subtype Handler subtype qualifier (can be NULL)
     * @param accountorgunit Account org unit qualifier (can be NULL)
     * @return Handler implementation class name
     */
    public String resolveHandler(String productType, String type, String subtype, String accountorgunit) {
        Map<String, Object> inputValues = new HashMap<>();
        inputValues.put("productType", productType);
        inputValues.put("type", type);
        inputValues.put("subtype", subtype);
        inputValues.put("accountorgunit", accountorgunit);
        
        DecisionTreeContext context = new DecisionTreeContext();
        context.setInputValues(inputValues);
        context.setTreeName(TREE_NAME);
        context.setMatchingStrategy(MatchingStrategy.EXACT_MATCH);
        
        DecisionTreeResult result = decisionTreeImpl.evaluate(context);
        
        if (result.isSuccess()) {
            LOGGER.info("Resolved handler: " + result.getValue() + 
                       " (MatchType: " + result.getMatchType() + 
                       ", Depth: " + result.getMatchedDepth() + ")");
            return result.getValue().toString();
        } else {
            LOGGER.warning("Failed to resolve handler: " + result.getErrorMessage());
            return "AlertHandlerIMPL"; // Default fallback
        }
    }
    
    /**
     * Resolve handler with detailed match information.
     * Returns full result including match type, depth, and path.
     */
    public DecisionTreeResult resolveHandlerDetailed(String productType, String type, String subtype, String accountorgunit) {
        Map<String, Object> inputValues = new HashMap<>();
        inputValues.put("productType", productType);
        inputValues.put("type", type);
        inputValues.put("subtype", subtype);
        inputValues.put("accountorgunit", accountorgunit);
        
        DecisionTreeContext context = new DecisionTreeContext();
        context.setInputValues(inputValues);
        context.setTreeName(TREE_NAME);
        context.setMatchingStrategy(MatchingStrategy.BEST_MATCH);
        
        DecisionTreeResult result = decisionTreeImpl.evaluate(context);
        
        LOGGER.info("Handler resolution result: " + result.getValue() + 
                   " (MatchType: " + result.getMatchType() + 
                   ", Depth: " + result.getMatchedDepth() + 
                   ", Path: " + result.getMatchedPath() + ")");
        
        return result;
    }
}
