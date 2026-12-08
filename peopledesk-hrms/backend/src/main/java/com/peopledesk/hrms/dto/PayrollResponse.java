package com.peopledesk.hrms.dto;

import com.peopledesk.hrms.entity.PayStatus;
import com.peopledesk.hrms.entity.Payroll;

import java.math.BigDecimal;

public record PayrollResponse(
        Long id,
        Long employeeId,
        String employeeName,
        String month,
        BigDecimal basic,
        BigDecimal hra,
        BigDecimal allowance,
        BigDecimal deductions,
        BigDecimal net,
        PayStatus status) {

    public static PayrollResponse from(Payroll p) {
        return new PayrollResponse(
                p.getId(), p.getEmployee().getId(), p.getEmployee().getFullName(), p.getPayMonth(),
                p.getBasic(), p.getHra(), p.getAllowance(), p.getDeductions(), p.net(), p.getStatus());
    }
}
