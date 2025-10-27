package com.icabo.rest;

import com.icabo.rules.Impl.NestedRuleSetImpl;
import com.icabo.rules.Impl.RuleSetImpl;
import com.icabo.rules.Rule;
import com.icabo.rules.RuleType;
import com.icabo.rules.context.*;
import com.icabo.rules.engine.RuleEngine;
import com.icabo.rules.entity.Condition;
import com.icabo.rules.entity.DateOperation;
import com.icabo.rules.entity.NestedRuleSetResult;
import com.icabo.rules.entity.RuleReference;
import com.icabo.rules.entity.RuleSetResult;
import com.icabo.rules.qualifiers.RuleTypeQualifierLiteral;
import com.icabo.rules.resolver.GlRuleResolver;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * RuleResource exposes endpoints for rule evaluation.
 *
 * <p>Supports new unified JSON format:
 * <ul>
 *   <li>Individual Rules: type="rule", ruleType="BOOLEAN|DATE_PERIOD|GL_LOOKUP", definition={...}</li>
 *   <li>RuleSets: type="ruleSet", returnType="boolean|context", logic="AND|OR|none", rules=[...]</li>
 *   <li>NestedRuleSets: type="nestedRuleSet", returnType="boolean|decision-based", logic="AND|OR", ruleSets=[...]</li>
 * </ul>
 *
 * The rule engine does not store rules. Each functional area/app is responsible for storing and providing rule JSONs.
 */
@Path("/rules")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@SuppressWarnings("unchecked")
public class RuleResource {

    @Inject
    RuleEngine engine;

    @Inject
    @Any
    Instance<Rule<?, ?>> ruleInstances;

    @Inject
    ObjectMapper mapper;

    @Inject
    GlRuleResolver resolver;

    @Inject
    RuleSetImpl ruleSetImpl;
    
    @Inject
    NestedRuleSetImpl nestedRuleSetImpl;
    
    @Inject
    com.icabo.rules.Impl.DecisionTreeImpl decisionTreeImpl;

    @GET
    @Path("/tree-structure")
    public Response getTreeStructure() {
        String tree = resolver.getTreeStructure();
        return Response.ok(tree).build();
    }

    /**
     * Main evaluation endpoint.
     * 
     * Accepts JSON in new unified format:
     * - For individual rule: {"type": "rule", "ruleType": "BOOLEAN", "definition": {...}, "fieldValues": {...}}
     * - For ruleSet: {"type": "ruleSet", "name": "...", "logic": "AND", "rules": [...], "sharedFieldValues": {...}}
     */
    @POST
    @Path("/evaluate")
    @Transactional
    public Response evaluateRule(Map<String, Object> request) {
        try {
            String type = (String) request.get("type");
            
            if (type == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of("error", "Missing 'type' field. Use 'rule' or 'ruleSet'."))
                        .build();
            }

            return switch (type.toLowerCase()) {
                case "rule" -> evaluateIndividualRule(request);
                case "ruleset" -> evaluateRuleSet(request);
                case "decisiontree" -> evaluateDecisionTree(request);
                default -> Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of("error", "Invalid type: " + type + ". Use 'rule', 'ruleSet', or 'decisionTree'."))
                        .build();
            };

        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    // ------------------------------------------------------
    // Individual Rule Evaluation
    // ------------------------------------------------------

    /**
     * Evaluate a single rule with new JSON format.
     * Expected format:
     * {
     *   "type": "rule",
     *   "ruleType": "BOOLEAN | DATE_PERIOD | GL_LOOKUP",
     *   "definition": { ... rule-specific content ... },
     *   "fieldValues": { ... runtime field values ... }
     * }
     */
    private Response evaluateIndividualRule(Map<String, Object> request) throws Exception {
        String ruleTypeStr = (String) request.get("ruleType");
        if (ruleTypeStr == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Missing 'ruleType' field"))
                    .build();
        }

        RuleType ruleType = RuleType.valueOf(ruleTypeStr.toUpperCase());
        Map<String, Object> definition = (Map<String, Object>) request.get("definition");
        Map<String, Object> fieldValues = (Map<String, Object>) request.get("fieldValues");

        Object result = switch (ruleType) {
            case BOOLEAN -> evaluateBooleanRule(definition, fieldValues);
            case DATE_PERIOD -> evaluateDatePeriodRule(definition, fieldValues);
            case GL_LOOKUP -> evaluateGLRule(definition, fieldValues);
            default -> throw new IllegalArgumentException("Unsupported rule type: " + ruleType);
        };

        return Response.ok(Map.of(
                "ruleType", ruleType.name(),
                "result", result
        )).build();
    }

    private Boolean evaluateBooleanRule(Map<String, Object> definition, Map<String, Object> fieldValues) {
        BooleanRuleContext ctx = new BooleanRuleContext();
        
        // Parse logic
        if (definition != null && definition.containsKey("logic")) {
            ctx.setLogic((String) definition.get("logic"));
        }
        
        // Parse conditions
        if (definition != null && definition.containsKey("conditions")) {
            List<Map<String, Object>> conditionsJson = (List<Map<String, Object>>) definition.get("conditions");
            List<Condition> conditions = conditionsJson.stream()
                    .map(this::parseCondition)
                    .collect(Collectors.toList());
            ctx.setConditions(conditions);
        }
        
        // Set field values
        if (fieldValues != null) {
            ctx.setFieldValues(fieldValues);
        }

        Rule<BooleanRuleContext, Boolean> rule = (Rule<BooleanRuleContext, Boolean>) 
                ruleInstances.select(new RuleTypeQualifierLiteral(RuleType.BOOLEAN)).get();
        return rule.evaluate(ctx);
    }

    private LocalDate evaluateDatePeriodRule(Map<String, Object> definition, Map<String, Object> fieldValues) {
        DatePeriodContext ctx = new DatePeriodContext();
        
        // Parse base date field
        if (definition != null && definition.containsKey("baseDate")) {
            ctx.setBaseDateField((String) definition.get("baseDate"));
        }
        
        // Parse operations
        if (definition != null && definition.containsKey("operations")) {
            List<Map<String, Object>> operationsJson = (List<Map<String, Object>>) definition.get("operations");
            List<DateOperation> operations = operationsJson.stream()
                    .map(this::parseDateOperation)
                    .collect(Collectors.toList());
            ctx.setOperations(operations);
        }
        
        // Set field values
        if (fieldValues != null) {
            ctx.setFieldValues(fieldValues);
        }

        Rule<DatePeriodContext, LocalDate> rule = (Rule<DatePeriodContext, LocalDate>) 
                ruleInstances.select(new RuleTypeQualifierLiteral(RuleType.DATE_PERIOD)).get();
        return rule.evaluate(ctx);
    }

    private String evaluateGLRule(Map<String, Object> definition, Map<String, Object> fieldValues) {
        GLRuleContext ctx = new GLRuleContext();
        
        if (definition != null) {
            ctx.setFinancialOperationType(safeGet(definition, "financialOperationType"));
            ctx.setProductType(safeGet(definition, "productType"));
            ctx.setProductCode(safeGet(definition, "productCode"));
            ctx.setPaymentType(safeGet(definition, "paymentType"));
            ctx.setCurrency(safeGet(definition, "currency"));
            ctx.setBalanceType(safeGet(definition, "balanceType"));
        }

        Rule<GLRuleContext, String> rule = (Rule<GLRuleContext, String>) 
                ruleInstances.select(new RuleTypeQualifierLiteral(RuleType.GL_LOOKUP)).get();
        return rule.evaluate(ctx);
    }

    // ------------------------------------------------------
    // RuleSet Evaluation
    // ------------------------------------------------------

    /**
     * Evaluate a ruleSet with new JSON format.
     * Expected format:
     * {
     *   "type": "ruleSet",
     *   "name": "RuleSetName",
     *   "returnType": "boolean | context",
     *   "logic": "AND | OR | none",
     *   "rules": [{"ref": "RuleName", "params": {...}}, ...],
     *   "sharedFieldValues": { ... },
     *   "ruleSpecificValues": { "RuleName": {...}, ... }
     * }
     */
    private Response evaluateRuleSet(Map<String, Object> request) {
        RuleSetContext ctx = new RuleSetContext();
        
        // Set basic fields
        if (request.containsKey("name")) {
            ctx.setName((String) request.get("name"));
        }
        if (request.containsKey("returnType")) {
            ctx.setReturnType((String) request.get("returnType"));
        }
        if (request.containsKey("logic")) {
            ctx.setLogic((String) request.get("logic"));
        }
        
        // Parse rules
        if (request.containsKey("rules")) {
            List<Map<String, Object>> rulesJson = (List<Map<String, Object>>) request.get("rules");
            for (Map<String, Object> ruleJson : rulesJson) {
                String ref = (String) ruleJson.get("ref");
                Map<String, Object> params = (Map<String, Object>) ruleJson.get("params");
                ctx.addRule(new RuleReference(ref, params));
            }
        }
        
        // Set shared field values
        if (request.containsKey("sharedFieldValues")) {
            Map<String, Object> sharedValues = (Map<String, Object>) request.get("sharedFieldValues");
            ctx.setSharedFieldValues(sharedValues);
        }
        
        // Set rule-specific values
        if (request.containsKey("ruleSpecificValues")) {
            Map<String, Map<String, Object>> ruleSpecific = 
                    (Map<String, Map<String, Object>>) request.get("ruleSpecificValues");
            ctx.setRuleSpecificValues(ruleSpecific);
        }
        
        // Evaluate
        RuleSetResult result = ruleSetImpl.evaluate(ctx);
        
        // Build response
        Map<String, Object> response = new HashMap<>();
        response.put("ruleSetName", result.getRuleSetName());
        response.put("returnType", result.getReturnType());
        response.put("results", result.getResults());
        
        if (result.getAggregatedResult() != null) {
            response.put("aggregatedResult", result.getAggregatedResult());
        }
        
        return Response.ok(response).build();
    }
    
    /**
     * Evaluate a NestedRuleSet by name.
     * 
     * Request format:
     * {
     *   "name": "PremiumAccountApproval",
     *   "inputData": {
     *     "accountBalance": 50000,
     *     "creditScore": 750,
     *     "accountAge": 5
     *   }
     * }
     */
    @POST
    @Path("/evaluate/nested")
    @Transactional
    public Response evaluateNestedRuleSet(Map<String, Object> request) {
        try {
            String name = (String) request.get("name");
            if (name == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of("error", "Missing 'name' field"))
                        .build();
            }
            
            Map<String, Object> inputData = (Map<String, Object>) request.get("inputData");
            if (inputData == null) {
                inputData = new HashMap<>();
            }
            
            // Evaluate nested ruleset by name
            NestedRuleSetResult result = nestedRuleSetImpl.evaluateByName(name, inputData);
            
            // Build response
            Map<String, Object> response = new HashMap<>();
            response.put("name", result.getName());
            response.put("result", result.isResult());
            response.put("logic", result.getLogic());
            response.put("childResults", result.getChildResults());
            
            // Add decision-based fields if present
            if (result.getEvaluationStrategy() != null) {
                response.put("evaluationStrategy", result.getEvaluationStrategy());
                response.put("decision", result.getDecision());
                response.put("matchedRuleSet", result.getMatchedRuleSet());
                response.put("matchedPriority", result.getMatchedPriority());
                response.put("allMatchingDecisions", result.getAllMatchingDecisions());
                response.put("allMatchingRuleSets", result.getAllMatchingRuleSets());
            }
            
            return Response.ok(response).build();
            
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    // ------------------------------------------------------
    // DecisionTree Evaluation
    // ------------------------------------------------------
    
    /**
     * Evaluate a decision tree.
     * Expected format:
     * {
     *   "type": "decisionTree",
     *   "treeName": "GL_ACCOUNT_MAPPING",
     *   "matchingStrategy": "EXACT_MATCH" | "BEST_MATCH",
     *   "inputValues": {
     *     "financialOperationType": "DEPOSIT",
     *     "currency": "USD",
     *     "accountType": "SAVINGS"
     *   }
     * }
     */
    private Response evaluateDecisionTree(Map<String, Object> request) throws Exception {
        String treeName = (String) request.get("treeName");
        if (treeName == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Missing 'treeName' field"))
                    .build();
        }
        
        // Parse matching strategy
        String strategyStr = (String) request.get("matchingStrategy");
        com.icabo.rules.entity.DecisionTreeContext.MatchingStrategy strategy = 
                com.icabo.rules.entity.DecisionTreeContext.MatchingStrategy.BEST_MATCH; // default
        
        if (strategyStr != null) {
            try {
                strategy = com.icabo.rules.entity.DecisionTreeContext.MatchingStrategy.valueOf(strategyStr);
            } catch (IllegalArgumentException e) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of("error", "Invalid matchingStrategy: " + strategyStr + 
                                      ". Use EXACT_MATCH or BEST_MATCH"))
                        .build();
            }
        }
        
        // Parse input values
        Map<String, Object> inputValues = (Map<String, Object>) request.get("inputValues");
        if (inputValues == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Missing 'inputValues' field"))
                    .build();
        }
        
        // Build context
        com.icabo.rules.entity.DecisionTreeContext context = 
                new com.icabo.rules.entity.DecisionTreeContext(treeName, strategy);
        context.setInputValues(inputValues);
        
        // Evaluate
        com.icabo.rules.entity.DecisionTreeResult result = decisionTreeImpl.evaluate(context);
        
        // Build response
        Map<String, Object> response = new HashMap<>();
        response.put("treeName", treeName);
        response.put("success", result.isSuccess());
        response.put("value", result.getValue());
        response.put("matchType", result.getMatchType());
        response.put("matchedPath", result.getMatchedPath());
        response.put("matchedDepth", result.getMatchedDepth());
        
        if (!result.isSuccess()) {
            response.put("errorMessage", result.getErrorMessage());
        }
        
        return Response.ok(response).build();
    }
    
    /**
     * Get decision tree structure for debugging.
     * GET /rules/decision-tree/{treeName}
     */
    @GET
    @Path("/decision-tree/{treeName}")
    public Response getDecisionTreeStructure(@PathParam("treeName") String treeName) {
        try {
            com.icabo.rules.entity.DecisionTreeDefinition treeDef = 
                    decisionTreeImpl.getTreeDefinition(treeName);
            
            Map<String, Object> response = new HashMap<>();
            response.put("treeName", treeDef.getTreeName());
            response.put("treeType", treeDef.getTreeType());
            response.put("matchingLevels", treeDef.getMatchingLevels());
            response.put("depth", treeDef.getDepth());
            response.put("globalDefault", treeDef.getGlobalDefault());
            response.put("root", buildNodeJson(treeDef.getRoot()));
            
            return Response.ok(response).build();
            
        } catch (Exception e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Tree not found: " + treeName))
                    .build();
        }
    }
    
    /**
     * Helper method to convert DecisionTreeNode to JSON structure.
     */
    private Map<String, Object> buildNodeJson(com.icabo.rules.entity.DecisionTreeNode node) {
        if (node == null) {
            return null;
        }
        
        Map<String, Object> nodeJson = new HashMap<>();
        nodeJson.put("nodeId", node.getNodeId());
        nodeJson.put("level", node.getLevel());
        nodeJson.put("matchValues", node.getMatchValues());
        nodeJson.put("isLeaf", node.isLeaf());
        nodeJson.put("leafValue", node.getLeafValue());
        nodeJson.put("defaultValue", node.getDefaultValue());
        
        if (node.getChildren() != null && !node.getChildren().isEmpty()) {
            List<Map<String, Object>> children = node.getChildren().stream()
                    .map(this::buildNodeJson)
                    .collect(Collectors.toList());
            nodeJson.put("children", children);
        }
        
        return nodeJson;
    }

    // ------------------------------------------------------
    // Helper methods for parsing
    // ------------------------------------------------------

    private Condition parseCondition(Map<String, Object> json) {
        Condition condition = new Condition();
        condition.setField((String) json.get("field"));
        condition.setOperator((String) json.get("operator"));
        condition.setValue(json.get("value"));
        condition.setValueType((String) json.get("valueType"));
        return condition;
    }

    private DateOperation parseDateOperation(Map<String, Object> json) {
        DateOperation operation = new DateOperation();
        operation.setOperation((String) json.get("operation"));
        operation.setDurationType((String) json.get("durationType"));
        operation.setDurationValue(((Number) json.get("durationValue")).intValue());
        return operation;
    }

    private String safeGet(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : null;
    }
}
