package com.icabo.dto;

import jakarta.validation.constraints.NotNull;
public class DurationRuleRequest {

    @NotNull(message = "'durationType' must not be null")
    public String durationType;  // DAYS, WEEKS, MONTHS, YEARS (for DateRule)
    @NotNull(message = "'durationValue' must not be null")
    public int durationValue;    // duration value
}
