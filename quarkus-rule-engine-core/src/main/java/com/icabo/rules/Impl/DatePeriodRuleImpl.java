package com.icabo.rules.Impl;

import com.icabo.rules.Rule;
import com.icabo.rules.RuleType;
import com.icabo.rules.context.DatePeriodContext;
import com.icabo.rules.entity.DateOperation;
import com.icabo.rules.qualifiers.RuleTypeQualifier;
import com.icabo.rules.repository.RuleDataRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

/**
 * DATE_PERIOD Rule Implementation.
 * 
 * Calculates dates by applying sequential period operations (ADD/SUBTRACT).
 * 
 * Example Rule JSON:
 * {
 *   "type": "rule",
 *   "ruleType": "DATE_PERIOD",
 *   "name": "CalculateMaturityDate",
 *   "returnType": "date",
 *   "definition": {
 *     "baseDate": "accountOpeningDate",
 *     "operations": [
 *       {"operation": "ADD", "durationType": "YEARS", "durationValue": 2},
 *       {"operation": "ADD", "durationType": "MONTHS", "durationValue": 6}
 *     ]
 *   }
 * }
 * 
 * Usage:
 * DatePeriodContext context = new DatePeriodContext();
 * context.setFieldValue("accountOpeningDate", LocalDate.of(2025, 1, 1));
 * context.setBaseDateField("accountOpeningDate");
 * context.setOperations(operations);
 * LocalDate result = rule.evaluate(context);
 */
@ApplicationScoped
@RuleTypeQualifier(RuleType.DATE_PERIOD)
public class DatePeriodRuleImpl implements Rule<DatePeriodContext, LocalDate> {

    @Inject
    Instance<RuleDataRepository> ruleDataRepositories;

    @Inject
    ObjectMapper mapper;

    /**
     * Evaluate the rule by applying operations to the base date.
     * 
     * @param context Contains baseDate and operations
     * @return Calculated date
     */
    @Override
    public LocalDate evaluate(DatePeriodContext context) {
        List<DateOperation> operations = context.getOperations();
        String baseDateField = context.getBaseDateField();
        
        if (operations == null || operations.isEmpty()) {
            throw new IllegalArgumentException("Operations cannot be null or empty");
        }
        
        // Get base date from context
        LocalDate result = context.getDateValue(baseDateField);
        if (result == null) {
            result = LocalDate.now(); // Default to current date if not provided
        }
        
        // Apply each operation sequentially
        for (DateOperation op : operations) {
            result = applyOperation(result, op);
        }
        
        return result;
    }
    
    /**
     * Apply a single date operation (ADD or SUBTRACT)
     */
    private LocalDate applyOperation(LocalDate date, DateOperation op) {
        String operation = op.getOperation();
        String durationType = op.getDurationType().toUpperCase();
        int durationValue = op.getDurationValue();
        
        // Determine the ChronoUnit
        ChronoUnit unit = switch (durationType) {
            case "DAYS" -> ChronoUnit.DAYS;
            case "WEEKS" -> ChronoUnit.WEEKS;
            case "MONTHS" -> ChronoUnit.MONTHS;
            case "YEARS" -> ChronoUnit.YEARS;
            default -> throw new IllegalArgumentException("Unsupported duration type: " + durationType);
        };
        
        // Apply ADD or SUBTRACT
        if ("ADD".equalsIgnoreCase(operation)) {
            return date.plus(durationValue, unit);
        } else if ("SUBTRACT".equalsIgnoreCase(operation)) {
            return date.minus(durationValue, unit);
        } else {
            throw new IllegalArgumentException("Unsupported operation: " + operation + ". Use ADD or SUBTRACT.");
        }
    }

    /**
     * Evaluate a rule by fetching it from the repository by name.
     * 
     * @param ruleName The name/ID of the rule to fetch
     * @param runtimeContext Optional runtime context with field values and operations override
     * @return Calculated date
     */
    @Override
    public LocalDate evaluateByName(String ruleName, DatePeriodContext runtimeContext) {
        // Find the RuleDataRepository that supports DATE_PERIOD rules
        RuleDataRepository repository = ruleDataRepositories.stream()
            .filter(repo -> repo.supports(RuleType.DATE_PERIOD.name()))
            .findFirst()
            .orElseThrow(() -> new IllegalStateException(
                "No RuleDataRepository found that supports " + RuleType.DATE_PERIOD + 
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
        DatePeriodContext context = new DatePeriodContext();
        
        // Get baseDate field name
        String baseDateField = (String) definition.get("baseDate");
        context.setBaseDateField(baseDateField);
        
        // Parse operations from JSON
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> operationsJson = (List<Map<String, Object>>) definition.get("operations");
        if (operationsJson != null) {
            List<DateOperation> operations = new ArrayList<>();
            for (Map<String, Object> opJson : operationsJson) {
                DateOperation op = new DateOperation();
                op.setOperation((String) opJson.get("operation"));
                op.setDurationType((String) opJson.get("durationType"));
                op.setDurationValue(Integer.parseInt(opJson.get("durationValue").toString()));
                operations.add(op);
            }
            context.setOperations(operations);
        }

        // Merge runtime context if provided
        if (runtimeContext != null) {
            // Merge field values
            if (runtimeContext.getFieldValues() != null && !runtimeContext.getFieldValues().isEmpty()) {
                context.getFieldValues().putAll(runtimeContext.getFieldValues());
            }
            
            // Override operations if runtime provides custom ones (full override)
            if (runtimeContext.hasCustomOperations()) {
                context.setOperations(runtimeContext.getOperations());
            }
        }

        // Evaluate using the standard evaluate method
        return evaluate(context);
    }

    @Override
    public RuleType getRuleType() {
        return RuleType.DATE_PERIOD;
    }

    /**
     * Prepare rule JSON from context for storage.
     * Creates a JSON representation in the new format.
     * 
     * @param context The context containing operations
     * @return JSON string representation
     */
    @Override
    public String prepareRuleJson(DatePeriodContext context) {
        try {
            ObjectNode json = mapper.createObjectNode();
            json.put("type", "rule");
            json.put("ruleType", RuleType.DATE_PERIOD.name());
            json.put("returnType", "date");
            
            // Build definition object
            ObjectNode definition = mapper.createObjectNode();
            
            if (context.getBaseDateField() != null) {
                definition.put("baseDate", context.getBaseDateField());
            }
            
            // Add operations array
            ArrayNode operationsArray = mapper.createArrayNode();
            List<DateOperation> operations = context.getOperations();
            
            if (operations != null) {
                for (DateOperation op : operations) {
                    ObjectNode opNode = mapper.createObjectNode();
                    opNode.put("operation", op.getOperation());
                    opNode.put("durationType", op.getDurationType());
                    opNode.put("durationValue", op.getDurationValue());
                    operationsArray.add(opNode);
                }
            }
            definition.set("operations", operationsArray);
            
            json.set("definition", definition);
            
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(json);
        } catch (Exception e) {
            throw new RuntimeException("Failed to prepare rule JSON", e);
        }
    }
}
