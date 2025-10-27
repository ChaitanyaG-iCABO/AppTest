package com.icabo.rules.engine;

import com.icabo.rules.Rule;
import com.icabo.rules.RuleType;
import com.icabo.rules.context.RuleContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.icabo.rules.context.RuleDefinitionRenderable;
import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.List;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RuleEngine {

    @Inject
    ObjectMapper mapper;

    /**
     * Execute a rule with a pre-built context.
     * @param rule the rule to execute
     * @param context the context containing input data
     * @return the evaluation result
     */
    public <C extends RuleContext,T> T executeRule(Rule<C, T> rule, C context) {
        return rule.evaluate(context);
    }

    /**
     * Execute a rule by fetching rule JSON by name.
     * The rule implementation will use RuleDataRepository to fetch the rule JSON.
     * @param rule the rule to execute
     * @param ruleName the name of the rule to fetch
     * @param runtimeContext optional runtime context to merge with stored rule (can be null)
     * @return the evaluation result
     */
    public <C extends RuleContext,T> T executeRuleByName(Rule<C, T> rule, String ruleName, C context) {
        return rule.evaluateByName(ruleName, context);
    }

    public <C extends RuleContext,T> List<T> executeRules(List<Rule<C, T>> rules, C context) {
        List<T> results = new ArrayList<>();
        for (Rule<C, T> rule : rules) {
            results.add(rule.evaluate(context));
        }
        return results;
    }


    /**
     * Build a JSON response containing the rule evaluation output.
     * @param value 
     */
    public <C extends RuleContext, T> JsonNode buildResponse(Object value) {
        // Output section
        ObjectNode output = mapper.createObjectNode();
        if (value != null) {
            JsonNode v = mapper.valueToTree(value);
            output.set("value", v);
            output.put("valueType", value.getClass().getSimpleName());
        } else {
            output.putNull("value");
        }
 
        return output;
    }

    /**
     * Build a simplified rule definition JSON (no input/output/metadata) that can be
     * stored as the canonical rule configuration. Currently implemented for DATE rules.
     * Example:
     * {
     *   "type": "DATE",
     *   "rules": [ {"durationType": "DAYS", "durationValue": 7}, ... ]
     * }
     */
    public <C extends RuleContext> JsonNode buildRuleDefinitionJson(RuleType type, C context) {
        ObjectNode root = mapper.createObjectNode();
       // if (ruleName != null) root.put("ruleName", ruleName);
        root.put("type", type.name());

        if (context instanceof RuleDefinitionRenderable renderable) {
            renderable.renderDefinition(root, mapper);
        } else {
            // Fallback: dump context as object tree for unknown types
            root.set("context", mapper.valueToTree(context));
        }
        return root;
    }
}
