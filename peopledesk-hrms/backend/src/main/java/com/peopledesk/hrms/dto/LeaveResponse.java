package com.peopledesk.hrms.dto;

import com.peopledesk.hrms.entity.LeaveRequest;
import com.peopledesk.hrms.entity.LeaveStatus;
import com.peopledesk.hrms.entity.LeaveType;

import java.time.LocalDate;

public record LeaveResponse(
        Long id,
        Long employeeId,
        String employeeName,
        LeaveType type,
        LocalDate fromDate,
        LocalDate toDate,
        int days,
        String reason,
        LeaveStatus status,
        LocalDate appliedOn,
        String decidedBy) {

    public static LeaveResponse from(LeaveRequest l) {
        return new LeaveResponse(
                l.getId(), l.getEmployee().getId(), l.getEmployee().getFullName(), l.getType(),
                l.getFromDate(), l.getToDate(), l.getDays(), l.getReason(), l.getStatus(),
                l.getAppliedOn(), l.getDecidedBy());
    }
}
