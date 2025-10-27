package com.icabo.dto;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class DurationRuleSetRequest {
    @NotNull(message = "'type' must not be null")
    public String type; // e.g., "DATE" for TD Maturity
    public String effectiveDate; // effective date in ISO format (YYYY-MM-DD)
    @NotEmpty(message = "'rules' list must not be empty")
    @Valid // ensures nested validation applies to rule objects too
    public List<DurationRuleRequest> rules; // multiple duration rules
}
