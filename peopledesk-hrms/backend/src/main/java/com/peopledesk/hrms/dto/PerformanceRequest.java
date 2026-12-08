package com.peopledesk.hrms.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PerformanceRequest(
        @NotNull @Min(0) @Max(100) Integer score) {
}
