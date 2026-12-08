package com.peopledesk.hrms.dto;

import java.util.List;
import java.util.Map;

/** Data for the Employee dashboard. */
public record EmployeeDashboard(
        int attendancePercent,
        Map<String, Integer> leaveBalance,
        Integer latestScore,
        HolidayResponse nextHoliday,
        List<MonthValue> performanceTrend,
        Map<String, Integer> workHours,
        List<MonthValue> payTrend) {
}
