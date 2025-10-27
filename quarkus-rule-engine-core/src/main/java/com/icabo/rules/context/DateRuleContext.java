package com.icabo.rules.context;

import java.time.LocalDate;
import java.util.List;

public class DateRuleContext extends RuleContext implements RuleDefinitionRenderable {
    private LocalDate effectiveDate;
    private List<String> durationTypes;
    private List<Integer> durationValues;

    public LocalDate getEffectiveDate() {
        return effectiveDate;
    }

    public void setEffectiveDate(LocalDate effectiveDate) {
        this.effectiveDate = effectiveDate;
    }

    public List<String> getDurationTypes() {
        return durationTypes;
    }

    public void setDurationTypes(List<String> durationTypes) {
        this.durationTypes = durationTypes;
    }

    public List<Integer> getDurationValues() {
        return durationValues;
    }

    public void setDurationValues(List<Integer> durationValues) {
        this.durationValues = durationValues;
    }

    @Override
    public void renderDefinition(com.fasterxml.jackson.databind.node.ObjectNode root, com.fasterxml.jackson.databind.ObjectMapper mapper) {
        var types = getDurationTypes();
        var values = getDurationValues();
        var arr = mapper.createArrayNode();
        if (types != null && values != null) {
            int size = Math.min(types.size(), values.size());
            for (int i = 0; i < size; i++) {
                var r = mapper.createObjectNode();
                r.put("durationType", types.get(i));
                r.put("durationValue", values.get(i));
                arr.add(r);
            }
        }
        root.set("rules", arr);
    }
}