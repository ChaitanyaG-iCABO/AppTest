package com.icabo.rules.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * JSON-based repository for RuleSets and NestedRuleSets.
 * Loads rule definitions from JSON files in the workspace root directory.
 * 
 * This implementation supports:
 * - Loading RuleSets (type: "ruleSet")
 * - Loading NestedRuleSets (type: "nestedRuleSet")
 */
@ApplicationScoped
public class JsonRuleDataRepository implements RuleDataRepository {

    private static final Logger LOG = Logger.getLogger(JsonRuleDataRepository.class);
    private static final String WORKSPACE_DIR = "c:\\Users\\ChaitanyaKumarGoddu\\Documents\\AppTest";
    
    @Inject
    ObjectMapper objectMapper;
    
    private Map<String, Map<String, Object>> ruleCache = new HashMap<>();
    
    @Override
    public <T> List<T> findAllByType(String ruleType, Class<T> dataClass) {
        // This repository doesn't support loading by type
        return Collections.emptyList();
    }

    @Override
    public Map<String, Object> getRuleJsonByName(String ruleName) {
        LOG.infof("Fetching rule JSON by name: %s", ruleName);
        
        // Check cache first
        if (ruleCache.containsKey(ruleName)) {
            return ruleCache.get(ruleName);
        }
        
        // Try to load from JSON file
        File ruleFile = new File(WORKSPACE_DIR, ruleName + ".json");
        if (!ruleFile.exists()) {
            LOG.warnf("Rule file not found: %s", ruleFile.getAbsolutePath());
            return null;
        }
        
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> ruleJson = objectMapper.readValue(ruleFile, Map.class);
            
            // Cache it for next time
            ruleCache.put(ruleName, ruleJson);
            
            LOG.infof("Loaded rule from file: %s", ruleFile.getAbsolutePath());
            return ruleJson;
        } catch (IOException e) {
            LOG.errorf(e, "Error loading rule file: %s", ruleFile.getAbsolutePath());
            return null;
        }
    }

    @Override
    public void reload(String ruleType) {
        // Clear cache for this rule type
        LOG.infof("Clearing cache for rule type: %s", ruleType);
        ruleCache.clear();
    }

    @Override
    public boolean supports(String ruleType) {
        // Support both RULESET and NESTED_RULESET types
        return "RULESET".equals(ruleType) || "NESTED_RULESET".equals(ruleType);
    }
}
