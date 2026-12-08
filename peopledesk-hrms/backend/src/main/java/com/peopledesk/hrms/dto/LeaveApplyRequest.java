package com.peopledesk.hrms.dto;

import com.peopledesk.hrms.entity.LeaveType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record LeaveApplyRequest(
        @NotNull LeaveType type,
        @NotNull LocalDate fromDate,
        @NotNull LocalDate toDate,
        @NotBlank String reason) {
}
