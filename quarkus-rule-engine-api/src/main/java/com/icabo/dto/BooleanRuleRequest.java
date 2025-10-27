package com.icabo.dto;

import jakarta.validation.constraints.NotNull;

public class BooleanRuleRequest {
    @NotNull(message = "'field' must not be null")
    public String field;  // field name to evaluate
    @NotNull(message = "'operator' must not be null")
    public String operator;  // EQUALS, NOT_EQUALS, etc.
    @NotNull(message = "'value' must not be null")
    public Boolean value;  // expected boolean value
}
