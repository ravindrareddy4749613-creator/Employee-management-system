package com.peopledesk.hrms.dto;

import com.peopledesk.hrms.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Used for both "add employee" and "edit employee". HR's salary and role values are ignored. */
public record EmployeeRequest(
        @NotBlank String fullName,
        @NotBlank @Email String email,
        String phone,
        @NotBlank String department,
        @NotBlank String jobTitle,
        LocalDate joinDate,
        @PositiveOrZero BigDecimal salary,
        Role role,
        Boolean active,
        String password) {
}
