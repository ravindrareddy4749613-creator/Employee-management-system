package com.peopledesk.hrms.dto;

import com.peopledesk.hrms.entity.Employee;
import com.peopledesk.hrms.entity.Role;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        String department,
        String jobTitle,
        LocalDate joinDate,
        BigDecimal salary,
        Role role,
        boolean active,
        int casualBalance,
        int sickBalance,
        int earnedBalance,
        int attendancePercent) {

    /** Salary is only included when the caller is allowed to see it (the owner, or the employee themself). */
    public static EmployeeResponse from(Employee e, boolean includeSalary) {
        return new EmployeeResponse(
                e.getId(), e.getFullName(), e.getEmail(), e.getPhone(), e.getDepartment(), e.getJobTitle(),
                e.getJoinDate(), includeSalary ? e.getSalary() : null, e.getRole(), e.isActive(),
                e.getCasualBalance(), e.getSickBalance(), e.getEarnedBalance(), e.getAttendancePercent());
    }
}
