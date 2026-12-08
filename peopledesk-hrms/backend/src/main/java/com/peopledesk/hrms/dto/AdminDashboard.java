package com.peopledesk.hrms.dto;

import java.util.List;
import java.util.Map;

/** Data for the Owner and HR dashboards. Payroll fields are null / empty for HR. */
public record AdminDashboard(
        long totalEmployees,
        long activeEmployees,
        long onLeaveToday,
        long pendingLeaves,
        Double monthlyPayroll,
        Map<String, Long> headcountByDepartment,
        Map<String, Long> leaveByStatus,
        List<MonthValue> performanceTrend,
        List<MonthValue> payrollTrend) {
}
