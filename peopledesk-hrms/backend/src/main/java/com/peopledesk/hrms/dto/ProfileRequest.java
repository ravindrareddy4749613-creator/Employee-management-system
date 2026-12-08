package com.peopledesk.hrms.dto;

import jakarta.validation.constraints.NotBlank;

/** What an employee may change about their own profile. */
public record ProfileRequest(
        @NotBlank String fullName,
        String phone) {
}
