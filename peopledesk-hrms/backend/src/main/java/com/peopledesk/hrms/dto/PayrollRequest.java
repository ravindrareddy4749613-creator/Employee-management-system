package com.peopledesk.hrms.dto;

import com.peopledesk.hrms.entity.PayStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/** Used to create a payroll record. For updates only the amounts and status are read. */
public record PayrollRequest(
        Long employeeId,
        @Pattern(regexp = "\\d{4}-\\d{2}", message = "must look like 2026-11") String month,
        @NotNull @PositiveOrZero BigDecimal basic,
        @NotNull @PositiveOrZero BigDecimal hra,
        @NotNull @PositiveOrZero BigDecimal allowance,
        @NotNull @PositiveOrZero BigDecimal deductions,
        PayStatus status) {
}
