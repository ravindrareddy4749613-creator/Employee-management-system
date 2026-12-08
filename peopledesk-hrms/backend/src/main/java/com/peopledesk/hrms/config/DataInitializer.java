package com.peopledesk.hrms.config;

import com.peopledesk.hrms.entity.Employee;
import com.peopledesk.hrms.entity.Holiday;
import com.peopledesk.hrms.entity.HolidayType;
import com.peopledesk.hrms.entity.LeaveRequest;
import com.peopledesk.hrms.entity.LeaveStatus;
import com.peopledesk.hrms.entity.LeaveType;
import com.peopledesk.hrms.entity.PayStatus;
import com.peopledesk.hrms.entity.Payroll;
import com.peopledesk.hrms.entity.PerformanceRecord;
import com.peopledesk.hrms.entity.Role;
import com.peopledesk.hrms.repository.EmployeeRepository;
import com.peopledesk.hrms.repository.HolidayRepository;
import com.peopledesk.hrms.repository.LeaveRequestRepository;
import com.peopledesk.hrms.repository.PayrollRepository;
import com.peopledesk.hrms.repository.PerformanceRepository;
import com.peopledesk.hrms.service.HistoryService;
import com.peopledesk.hrms.util.DateUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Random;

/** Fills an empty database with demo data the first time the application starts. */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final EmployeeRepository employees;
    private final HolidayRepository holidays;
    private final PayrollRepository payrolls;
    private final PerformanceRepository performance;
    private final LeaveRequestRepository leaves;
    private final HistoryService history;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (employees.count() > 0) {
            return;
        }

        Employee owner = employee("Rajesh Mehta", "owner@company.com", "Owner@123", Role.OWNER,
                "Management", "Founder & CEO", "250000", "2016-04-01", 98);
        Employee hr = employee("Priya Nair", "hr@company.com", "Hr@123", Role.HR,
                "HR", "HR Manager", "85000", "2019-07-15", 97);
        Employee arjun = employee("Arjun Reddy", "arjun@company.com", "Emp@123", Role.EMPLOYEE,
                "Engineering", "Software Engineer", "72000", "2021-01-10", 95);
        Employee sneha = employee("Sneha Kulkarni", "sneha@company.com", "Emp@123", Role.EMPLOYEE,
                "Design", "UI/UX Designer", "60000", "2022-03-21", 96);
        Employee imran = employee("Imran Sheikh", "imran@company.com", "Emp@123", Role.EMPLOYEE,
                "Sales", "Sales Executive", "48000", "2023-06-05", 92);
        Employee divya = employee("Divya Rao", "divya@company.com", "Emp@123", Role.EMPLOYEE,
                "Engineering", "QA Engineer", "55000", "2022-09-12", 94);
        Employee karthik = employee("Karthik Iyer", "karthik@company.com", "Emp@123", Role.EMPLOYEE,
                "Finance", "Accountant", "52000", "2020-11-02", 97);
        Employee ananya = employee("Ananya Das", "ananya@company.com", "Emp@123", Role.EMPLOYEE,
                "Support", "Support Lead", "46000", "2023-01-16", 93);

        history.log(hr, LocalDate.of(2022, 4, 1), "Promoted to HR Manager");
        history.log(arjun, LocalDate.of(2023, 4, 1), "Promoted to Software Engineer");
        history.log(arjun, LocalDate.of(2025, 4, 1), "Salary revised to INR 72000");
        history.log(ananya, LocalDate.of(2025, 1, 1), "Promoted to Support Lead");

        List<Employee> everyone = List.of(owner, hr, arjun, sneha, imran, divya, karthik, ananya);
        int[] baseScores = {90, 85, 82, 84, 76, 82, 86, 78};
        seedPerformanceAndPayroll(everyone, baseScores);
        seedHolidays();
        seedLeaves(arjun, sneha, imran, divya, ananya);
    }

    private Employee employee(String name, String email, String rawPassword, Role role, String department,
                              String title, String salary, String joined, int attendance) {
        Employee e = new Employee();
        e.setFullName(name);
        e.setEmail(email);
        e.setPassword(passwordEncoder.encode(rawPassword));
        e.setRole(role);
        e.setDepartment(department);
        e.setJobTitle(title);
        e.setSalary(new BigDecimal(salary));
        e.setJoinDate(LocalDate.parse(joined));
        e.setPhone("+91 98" + (40000000 + new Random(name.hashCode()).nextInt(9999999)));
        e.setAttendancePercent(attendance);
        e = employees.save(e);
        history.log(e, e.getJoinDate(), "Joined as " + title);
        return e;
    }

    private void seedPerformanceAndPayroll(List<Employee> people, int[] baseScores) {
        Random random = new Random(7);
        List<YearMonth> months = DateUtils.lastMonths(6);

        for (int i = 0; i < people.size(); i++) {
            Employee e = people.get(i);
            for (int m = 0; m < months.size(); m++) {
                PerformanceRecord r = new PerformanceRecord();
                r.setEmployee(e);
                r.setRecordMonth(months.get(m).toString());
                r.setScore(Math.min(99, baseScores[i] - (5 - m) + random.nextInt(5)));
                r.setProjectHours(40 + random.nextInt(25));
                r.setMeetingHours(10 + random.nextInt(15));
                r.setTrainingHours(5 + random.nextInt(8));
                r.setSupportHours(10 + random.nextInt(15));
                performance.save(r);

                Payroll p = new Payroll();
                p.setEmployee(e);
                p.setPayMonth(months.get(m).toString());
                p.setBasic(e.getSalary());
                p.setHra(portion(e.getSalary(), "0.40"));
                p.setAllowance(portion(e.getSalary(), "0.10"));
                p.setDeductions(portion(e.getSalary(), "0.17"));
                p.setStatus(m == months.size() - 1 ? PayStatus.PENDING : PayStatus.PAID);
                payrolls.save(p);
            }
        }
    }

    private void seedHolidays() {
        holiday("Republic Day", LocalDate.of(2026, 1, 26), HolidayType.PUBLIC);
        holiday("Holi", LocalDate.of(2026, 3, 4), HolidayType.PUBLIC);
        holiday("Independence Day", LocalDate.of(2026, 8, 15), HolidayType.PUBLIC);
        holiday("Gandhi Jayanti", LocalDate.of(2026, 10, 2), HolidayType.PUBLIC);
        holiday("Dussehra", LocalDate.of(2026, 10, 20), HolidayType.PUBLIC);
        holiday("Diwali", LocalDate.of(2026, 11, 8), HolidayType.PUBLIC);
        holiday("Company Annual Day", LocalDate.of(2026, 12, 18), HolidayType.COMPANY);
        holiday("Christmas", LocalDate.of(2026, 12, 25), HolidayType.PUBLIC);
        holiday("Republic Day", LocalDate.of(2027, 1, 26), HolidayType.PUBLIC);
    }

    private void seedLeaves(Employee arjun, Employee sneha, Employee imran, Employee divya, Employee ananya) {
        LocalDate today = LocalDate.now();
        leave(arjun, LeaveType.CASUAL, today.plusDays(2), today.plusDays(3), "Family function", LeaveStatus.PENDING);
        leave(sneha, LeaveType.SICK, today.minusDays(1), today, "Viral fever", LeaveStatus.APPROVED);
        leave(imran, LeaveType.EARNED, today.plusDays(10), today.plusDays(14), "Trip to Goa", LeaveStatus.PENDING);
        leave(divya, LeaveType.CASUAL, today.minusDays(20), today.minusDays(19), "Personal work", LeaveStatus.APPROVED);
        leave(ananya, LeaveType.SICK, today.minusDays(8), today.minusDays(8), "Dental visit", LeaveStatus.REJECTED);
    }

    private void leave(Employee e, LeaveType type, LocalDate from, LocalDate to, String reason, LeaveStatus status) {
        LeaveRequest l = new LeaveRequest();
        l.setEmployee(e);
        l.setType(type);
        l.setFromDate(from);
        l.setToDate(to);
        l.setDays(Math.max(1, DateUtils.countWeekdays(from, to)));
        l.setReason(reason);
        l.setStatus(status);
        l.setAppliedOn(from.minusDays(5));
        if (status != LeaveStatus.PENDING) {
            l.setDecidedBy("Priya Nair");
        }
        leaves.save(l);

        if (status == LeaveStatus.APPROVED) {
            e.changeBalance(type, -l.getDays());
            employees.save(e);
        }
    }

    private void holiday(String name, LocalDate date, HolidayType type) {
        Holiday h = new Holiday();
        h.setName(name);
        h.setDate(date);
        h.setType(type);
        holidays.save(h);
    }

    private BigDecimal portion(BigDecimal amount, String rate) {
        return amount.multiply(new BigDecimal(rate)).setScale(2, RoundingMode.HALF_UP);
    }
}
