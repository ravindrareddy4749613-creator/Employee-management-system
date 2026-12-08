package com.peopledesk.hrms.dto;

import com.peopledesk.hrms.entity.HolidayType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record HolidayRequest(
        @NotBlank String name,
        @NotNull LocalDate date,
        @NotNull HolidayType type) {
}
