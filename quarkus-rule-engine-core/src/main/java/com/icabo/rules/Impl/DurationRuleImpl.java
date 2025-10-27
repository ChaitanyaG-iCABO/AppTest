package com.icabo.rules.Impl;

import com.icabo.rules.Rule;
import com.icabo.rules.RuleType;
import com.icabo.rules.context.DateRuleContext;
import com.icabo.rules.qualifiers.RuleTypeQualifier;
import com.icabo.rules.repository.RuleDataRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

@ApplicationScoped
@RuleTypeQualifier(RuleType.DATE)
public class DurationRuleImpl implements Rule<DateRuleContext,LocalDate> {

    @Inject
    Instance<RuleDataRepository> ruleDataRepositories;

    @Inject
    ObjectMapper mapper;

    @Override
    public LocalDate evaluate(DateRuleContext context) {
    LocalDate effectiveDateStr = context.getEffectiveDate();
        LocalDate maturity = effectiveDateStr != null ? effectiveDateStr : LocalDate.now();
    List<String> durationTypes = context.getDurationTypes();
    List<Integer> durationValues = context.getDurationValues();

        if (durationTypes == null || durationValues == null || durationTypes.size() != durationValues.size()) {
            throw new IllegalArgumentException("Duration types and values must be non-null and of the same size");
        }
        for (int i = 0; i < durationTypes.size(); i++) {
            String durationType = durationTypes.get(i).toUpperCase();
            int durationValue = durationValues.get(i);

            switch (durationType) {
                case "DAYS" -> maturity = maturity.plus(durationValue, ChronoUnit.DAYS);
                case "WEEKS" -> maturity = maturity.plus(durationValue, ChronoUnit.WEEKS);
                case "MONTHS" -> maturity = maturity.plus(durationValue, ChronoUnit.MONTHS);
                case "YEARS" -> maturity = maturity.plus(durationValue, ChronoUnit.YEARS);
                default -> throw new IllegalArgumentException("Unsupported term type: " + durationType);
            }
        }
        return maturity;
    }

    @Override
    public LocalDate evaluateByName(String ruleName, DateRuleContext runtimeContext) {
        // Find the RuleDataRepository that supports DATE rules
        RuleDataRepository repository = ruleDataRepositories.stream()
            .filter(repo -> repo.supports(RuleType.DATE.name()))
            .findFirst()
            .orElseThrow(() -> new IllegalStateException(
                "No RuleDataRepository found that supports " + RuleType.DATE + 
                ". The functional app must implement RuleDataRepository interface."
            ));

        // Fetch rule JSON from the app's repository
        Map<String, Object> ruleJson = repository.getRuleJsonByName(ruleName);
        if (ruleJson == null) {
            throw new IllegalArgumentException("Rule not found: " + ruleName);
        }

        // Build context from JSON
        DateRuleContext context = new DateRuleContext();
        if (ruleJson.containsKey("effectiveDate")) {
            context.setEffectiveDate(LocalDate.parse(ruleJson.get("effectiveDate").toString()));
        }

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rules = (List<Map<String, Object>>) ruleJson.get("rules");
        if (rules != null) {
            context.setDurationTypes(rules.stream()
                .map(r -> r.get("durationType").toString())
                .collect(Collectors.toList()));
            context.setDurationValues(rules.stream()
                .map(r -> Integer.parseInt(r.get("durationValue").toString()))
                .collect(Collectors.toList()));
        }

        // Merge runtime context if provided (e.g., override effectiveDate)
        if (runtimeContext != null) {
            if (runtimeContext.getEffectiveDate() != null) {
                context.setEffectiveDate(runtimeContext.getEffectiveDate());
            }
            if (runtimeContext.getDurationTypes() != null) {
                context.setDurationTypes(runtimeContext.getDurationTypes());
            }
            if (runtimeContext.getDurationValues() != null) {
                context.setDurationValues(runtimeContext.getDurationValues());
            }
        }

        // Evaluate using the standard evaluate method
        return evaluate(context);
    }

    @Override
    public RuleType getRuleType() {
        return RuleType.DATE;
    }

    @Override
    public String prepareRuleJson(DateRuleContext context) {
        try {
            ObjectNode json = mapper.createObjectNode();
            json.put("type", RuleType.DATE.name());
            
            if (context.getEffectiveDate() != null) {
                json.put("effectiveDate", context.getEffectiveDate().toString());
            }
            
            ArrayNode rulesArray = mapper.createArrayNode();
            List<String> durationTypes = context.getDurationTypes();
            List<Integer> durationValues = context.getDurationValues();
            
            if (durationTypes != null && durationValues != null) {
                for (int i = 0; i < durationTypes.size(); i++) {
                    ObjectNode ruleNode = mapper.createObjectNode();
                    ruleNode.put("durationType", durationTypes.get(i));
                    ruleNode.put("durationValue", durationValues.get(i));
                    rulesArray.add(ruleNode);
                }
            }
            json.set("rules", rulesArray);
            
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(json);
        } catch (Exception e) {
            throw new RuntimeException("Failed to prepare rule JSON", e);
        }
    }
}
