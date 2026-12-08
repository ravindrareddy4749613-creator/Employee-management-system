package com.peopledesk.hrms.dto;

import com.peopledesk.hrms.entity.Role;

public record LoginResponse(
        String token,
        Long id,
        String name,
        String email,
        Role role) {
}
