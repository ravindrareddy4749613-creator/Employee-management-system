package com.peopledesk.hrms.dto;

import com.peopledesk.hrms.entity.LeaveStatus;
import jakarta.validation.constraints.NotNull;

public record LeaveStatusRequest(@NotNull LeaveStatus status) {
}
