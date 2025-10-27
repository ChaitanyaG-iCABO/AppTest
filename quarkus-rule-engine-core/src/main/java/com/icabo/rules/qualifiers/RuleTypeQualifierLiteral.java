package com.icabo.rules.qualifiers;

import jakarta.enterprise.util.AnnotationLiteral;
import com.icabo.rules.RuleType;

public final class RuleTypeQualifierLiteral extends AnnotationLiteral<RuleTypeQualifier> implements RuleTypeQualifier {
    private static final long serialVersionUID = 1L;
    private final RuleType value;

    public RuleTypeQualifierLiteral(RuleType value) {
        this.value = value;
    }

    @Override
    public RuleType value() {
        return value;
    }
}