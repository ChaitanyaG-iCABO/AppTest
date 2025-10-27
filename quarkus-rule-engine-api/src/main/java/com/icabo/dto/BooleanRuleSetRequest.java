package com.icabo.dto;

import java.util.List;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.Valid;

public class BooleanRuleSetRequest {
    @NotNull(message = "'type' field must not be null")
    public String type; 
    public String logicalOperator; // AND, OR (for BooleanRule)
    @NotEmpty(message = "'rules' list must not be empty")
    @Valid // ensures nested validation applies to rule objects too
    public List<BooleanRuleRequest> rules; // multiple boolean rules

}
