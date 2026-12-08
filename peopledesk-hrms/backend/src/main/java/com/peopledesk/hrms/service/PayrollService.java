package com.peopledesk.hrms.service;

import com.peopledesk.hrms.dto.PayrollRequest;
import com.peopledesk.hrms.dto.PayrollResponse;
import com.peopledesk.hrms.entity.Employee;
import com.peopledesk.hrms.entity.PayStatus;
import com.peopledesk.hrms.entity.Payroll;
import com.peopledesk.hrms.exception.BadRequestException;
import com.peopledesk.hrms.exception.ResourceNotFoundException;
import com.peopledesk.hrms.repository.EmployeeRepository;
import com.peopledesk.hrms.repository.PayrollRepository;
import com.peopledesk.hrms.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Payroll is an OWNER-only area, except that every person can read their own payslips. */
@Service
@RequiredArgsConstructor
@Transactional
public class PayrollService {

    private static final BigDecimal HRA_RATE = new BigDecimal("0.40");
    private static final BigDecimal ALLOWANCE_RATE = new BigDecimal("0.10");
    private static final BigDecimal DEDUCTION_RATE = new BigDecimal("0.17");

    private final PayrollRepository payrolls;
    private final EmployeeRepository employees;
    private final CurrentUser currentUser;

    @Transactional(readOnly = true)
    public List<PayrollResponse> forMonth(String month) {
        validateMonth(month);
        return payrolls.findByPayMonthOrderByEmployeeFullNameAsc(month).stream().map(PayrollResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<PayrollResponse> mine() {
        Long myId = currentUser.get().getId();
        return payrolls.findByEmployeeIdOrderByPayMonthDesc(myId).stream().map(PayrollResponse::from).toList();
    }

    public PayrollResponse create(PayrollRequest req) {
        if (req.employeeId() == null || req.month() == null) {
            throw new BadRequestException("employeeId and month are required");
        }
        validateMonth(req.month());
        Employee employee = employees.findById(req.employeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee " + req.employeeId() + " not found"));
        if (payrolls.existsByEmployeeIdAndPayMonth(employee.getId(), req.month())) {
            throw new BadRequestException("Payroll for this employee and month already exists");
        }
        Payroll p = new Payroll();
        p.setEmployee(employee);
        p.setPayMonth(req.month());
        copyAmounts(p, req);
        return PayrollResponse.from(payrolls.save(p));
    }

    public PayrollResponse update(Long id, PayrollRequest req) {
        Payroll p = find(id);
        copyAmounts(p, req);
        return PayrollResponse.from(p);
    }

    public PayrollResponse markPaid(Long id) {
        Payroll p = find(id);
        p.setStatus(PayStatus.PAID);
        return PayrollResponse.from(p);
    }

    public void delete(Long id) {
        payrolls.delete(find(id));
    }

    /** Creates a PENDING payroll record for every active employee that does not have one yet for the month. */
    public int generate(String month) {
        validateMonth(month);
        int created = 0;
        for (Employee e : employees.findAll()) {
            if (!e.isActive() || payrolls.existsByEmployeeIdAndPayMonth(e.getId(), month)) {
                continue;
            }
            Payroll p = new Payroll();
            p.setEmployee(e);
            p.setPayMonth(month);
            p.setBasic(e.getSalary());
            p.setHra(portion(e.getSalary(), HRA_RATE));
            p.setAllowance(portion(e.getSalary(), ALLOWANCE_RATE));
            p.setDeductions(portion(e.getSalary(), DEDUCTION_RATE));
            p.setStatus(PayStatus.PENDING);
            payrolls.save(p);
            created++;
        }
        return created;
    }

    private void copyAmounts(Payroll p, PayrollRequest req) {
        p.setBasic(req.basic());
        p.setHra(req.hra());
        p.setAllowance(req.allowance());
        p.setDeductions(req.deductions());
        if (req.status() != null) {
            p.setStatus(req.status());
        }
    }

    private BigDecimal portion(BigDecimal amount, BigDecimal rate) {
        return amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }

    private void validateMonth(String month) {
        try {
            YearMonth.parse(month);
        } catch (DateTimeParseException | NullPointerException ex) {
            throw new BadRequestException("Month must look like 2026-11");
        }
    }

    private Payroll find(Long id) {
        return payrolls.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payroll record " + id + " not found"));
    }
}
