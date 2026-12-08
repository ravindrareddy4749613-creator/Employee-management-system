package com.peopledesk.hrms.service;

import com.peopledesk.hrms.dto.AdminDashboard;
import com.peopledesk.hrms.dto.EmployeeDashboard;
import com.peopledesk.hrms.dto.HolidayResponse;
import com.peopledesk.hrms.dto.MonthValue;
import com.peopledesk.hrms.entity.Employee;
import com.peopledesk.hrms.entity.LeaveStatus;
import com.peopledesk.hrms.entity.PerformanceRecord;
import com.peopledesk.hrms.entity.Payroll;
import com.peopledesk.hrms.entity.Role;
import com.peopledesk.hrms.repository.EmployeeRepository;
import com.peopledesk.hrms.repository.HolidayRepository;
import com.peopledesk.hrms.repository.LeaveRequestRepository;
import com.peopledesk.hrms.repository.PayrollRepository;
import com.peopledesk.hrms.repository.PerformanceRepository;
import com.peopledesk.hrms.security.CurrentUser;
import com.peopledesk.hrms.util.DateUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** Builds the numbers behind the dashboard charts. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private static final int TREND_MONTHS = 6;

    private final EmployeeRepository employees;
    private final LeaveRequestRepository leaves;
    private final PayrollRepository payrolls;
    private final PerformanceRepository performance;
    private final HolidayRepository holidays;
    private final CurrentUser currentUser;

    public AdminDashboard admin() {
        boolean owner = currentUser.get().getRole() == Role.OWNER;
        LocalDate today = LocalDate.now();
        List<String> months = monthKeys();

        List<Employee> all = employees.findAll();
        List<Employee> active = all.stream().filter(Employee::isActive).toList();

        Map<String, Long> headcount = active.stream().collect(Collectors.groupingBy(
                e -> e.getDepartment() == null ? "Unassigned" : e.getDepartment(),
                TreeMap::new, Collectors.counting()));

        Map<String, Long> leaveByStatus = new LinkedHashMap<>();
        for (LeaveStatus s : LeaveStatus.values()) {
            leaveByStatus.put(s.name(), leaves.countByStatus(s));
        }

        long onLeaveToday = leaves.countByStatusAndFromDateLessThanEqualAndToDateGreaterThanEqual(
                LeaveStatus.APPROVED, today, today);

        List<MonthValue> payTrend = owner ? payrollTrend(months) : List.of();
        Double monthlyPayroll = owner && !payTrend.isEmpty() ? payTrend.get(payTrend.size() - 1).value() : null;

        return new AdminDashboard(
                all.size(), active.size(), onLeaveToday, leaves.countByStatus(LeaveStatus.PENDING),
                monthlyPayroll, headcount, leaveByStatus, averagePerformance(months), payTrend);
    }

    public EmployeeDashboard employee() {
        Employee me = currentUser.get();
        List<String> months = monthKeys();

        Map<String, Integer> balance = new LinkedHashMap<>();
        balance.put("CASUAL", me.getCasualBalance());
        balance.put("SICK", me.getSickBalance());
        balance.put("EARNED", me.getEarnedBalance());

        List<PerformanceRecord> records = performance.findByEmployeeIdAndRecordMonthIn(me.getId(), months).stream()
                .sorted(Comparator.comparing(PerformanceRecord::getRecordMonth))
                .toList();
        Map<String, Integer> scoreByMonth = records.stream()
                .collect(Collectors.toMap(PerformanceRecord::getRecordMonth, PerformanceRecord::getScore));
        List<MonthValue> performanceTrend = months.stream()
                .map(m -> new MonthValue(m, scoreByMonth.getOrDefault(m, 0)))
                .toList();

        PerformanceRecord latest = records.isEmpty() ? null : records.get(records.size() - 1);
        Map<String, Integer> workHours = new LinkedHashMap<>();
        workHours.put("Projects", latest == null ? 0 : latest.getProjectHours());
        workHours.put("Meetings", latest == null ? 0 : latest.getMeetingHours());
        workHours.put("Training", latest == null ? 0 : latest.getTrainingHours());
        workHours.put("Support", latest == null ? 0 : latest.getSupportHours());

        Map<String, Double> netByMonth = payrolls.findByEmployeeIdAndPayMonthIn(me.getId(), months).stream()
                .collect(Collectors.toMap(Payroll::getPayMonth, p -> p.net().doubleValue()));
        List<MonthValue> payTrend = months.stream()
                .map(m -> new MonthValue(m, netByMonth.getOrDefault(m, 0.0)))
                .toList();

        HolidayResponse next = holidays.findFirstByDateGreaterThanEqualOrderByDateAsc(LocalDate.now())
                .map(HolidayResponse::from).orElse(null);

        return new EmployeeDashboard(
                me.getAttendancePercent(), balance, latest == null ? null : latest.getScore(),
                next, performanceTrend, workHours, payTrend);
    }

    private List<MonthValue> averagePerformance(List<String> months) {
        Map<String, Double> avg = performance.findByRecordMonthIn(months).stream()
                .collect(Collectors.groupingBy(PerformanceRecord::getRecordMonth,
                        Collectors.averagingInt(PerformanceRecord::getScore)));
        return months.stream()
                .map(m -> new MonthValue(m, Math.round(avg.getOrDefault(m, 0.0))))
                .toList();
    }

    private List<MonthValue> payrollTrend(List<String> months) {
        Map<String, Double> total = payrolls.findByPayMonthIn(months).stream()
                .collect(Collectors.groupingBy(Payroll::getPayMonth,
                        Collectors.summingDouble(p -> p.net().doubleValue())));
        return months.stream().map(m -> new MonthValue(m, total.getOrDefault(m, 0.0))).toList();
    }

    private List<String> monthKeys() {
        return DateUtils.lastMonths(TREND_MONTHS).stream().map(YearMonth::toString).toList();
    }
}
