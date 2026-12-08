package com.peopledesk.hrms.service;

import com.peopledesk.hrms.dto.EmployeeRequest;
import com.peopledesk.hrms.dto.EmployeeResponse;
import com.peopledesk.hrms.dto.HistoryResponse;
import com.peopledesk.hrms.entity.Employee;
import com.peopledesk.hrms.entity.PerformanceRecord;
import com.peopledesk.hrms.entity.Role;
import com.peopledesk.hrms.exception.BadRequestException;
import com.peopledesk.hrms.exception.ResourceNotFoundException;
import com.peopledesk.hrms.repository.EmployeeRepository;
import com.peopledesk.hrms.repository.LeaveRequestRepository;
import com.peopledesk.hrms.repository.PayrollRepository;
import com.peopledesk.hrms.repository.PerformanceRepository;
import com.peopledesk.hrms.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Employee management.
 * OWNER: everything. HR: add and edit, but never salary, role or the owner account, and no delete.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeService {

    private final EmployeeRepository employees;
    private final LeaveRequestRepository leaves;
    private final PayrollRepository payrolls;
    private final PerformanceRepository performance;
    private final HistoryService history;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUser currentUser;

    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAll() {
        boolean salaryVisible = isOwner(currentUser.get());
        return employees.findAll(Sort.by("id")).stream()
                .map(e -> EmployeeResponse.from(e, salaryVisible))
                .toList();
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findById(Long id) {
        return EmployeeResponse.from(find(id), isOwner(currentUser.get()));
    }

    @Transactional(readOnly = true)
    public EmployeeResponse me() {
        return EmployeeResponse.from(currentUser.get(), true);
    }

    /** Any signed-in person can change their own name and phone. Email, role and salary stay locked. */
    public EmployeeResponse updateMyProfile(String fullName, String phone) {
        Employee me = currentUser.get();
        String newName = fullName.trim();
        String newPhone = phone == null ? null : phone.trim();
        if (!newName.equals(me.getFullName())) {
            history.log(me, "Name changed from " + me.getFullName() + " to " + newName);
            me.setFullName(newName);
        }
        if (newPhone != null && !newPhone.equals(me.getPhone())) {
            me.setPhone(newPhone);
            history.log(me, "Phone number updated");
        }
        return EmployeeResponse.from(me, true);
    }

    /** The person must give their current password before choosing a new one. */
    public void changeMyPassword(String currentPassword, String newPassword) {
        Employee me = currentUser.get();
        if (!passwordEncoder.matches(currentPassword, me.getPassword())) {
            throw new BadRequestException("Your current password is not correct");
        }
        if (passwordEncoder.matches(newPassword, me.getPassword())) {
            throw new BadRequestException("Choose a password that is different from the current one");
        }
        me.setPassword(passwordEncoder.encode(newPassword));
        history.log(me, "Password changed");
    }

    @Transactional(readOnly = true)
    public List<HistoryResponse> history(Long id) {
        find(id);
        return history.of(id);
    }

    @Transactional(readOnly = true)
    public List<HistoryResponse> myHistory() {
        return history.of(currentUser.get().getId());
    }

    public EmployeeResponse create(EmployeeRequest req) {
        Employee caller = currentUser.get();
        boolean owner = isOwner(caller);
        String email = req.email().trim().toLowerCase();
        if (employees.existsByEmail(email)) {
            throw new BadRequestException("Another employee already uses this email");
        }

        Employee e = new Employee();
        applyFields(e, req, owner);
        e.setEmail(email);
        if (req.password() == null || req.password().isBlank()) {
            throw new BadRequestException("Set a password for the new employee");
        }
        checkPasswordStrength(req.password());
        e.setPassword(passwordEncoder.encode(req.password()));
        e = employees.save(e);

        history.log(e, e.getJoinDate(), "Joined as " + e.getJobTitle());
        return EmployeeResponse.from(e, owner);
    }

    public EmployeeResponse update(Long id, EmployeeRequest req) {
        Employee caller = currentUser.get();
        boolean owner = isOwner(caller);
        Employee e = find(id);

        if (!owner && e.getRole() == Role.OWNER) {
            throw new AccessDeniedException("HR cannot edit the owner account");
        }
        String email = req.email().trim().toLowerCase();
        if (employees.existsByEmailAndIdNot(email, id)) {
            throw new BadRequestException("Another employee already uses this email");
        }

        String oldTitle = e.getJobTitle();
        String oldDepartment = e.getDepartment();
        var oldSalary = e.getSalary();

        applyFields(e, req, owner);
        e.setEmail(email);
        if (req.password() != null && !req.password().isBlank()) {
            checkPasswordStrength(req.password());
            e.setPassword(passwordEncoder.encode(req.password()));
            history.log(e, "Password reset by " + caller.getFullName());
        }

        if (!e.getJobTitle().equals(oldTitle)) {
            history.log(e, "Title changed to " + e.getJobTitle());
        }
        if (e.getDepartment() != null && !e.getDepartment().equals(oldDepartment)) {
            history.log(e, "Moved to the " + e.getDepartment() + " department");
        }
        if (owner && e.getSalary().compareTo(oldSalary) != 0) {
            history.log(e, "Salary revised to INR " + e.getSalary().toBigInteger());
        }
        history.log(e, "Profile updated by " + caller.getFullName());
        return EmployeeResponse.from(e, owner);
    }

    public void delete(Long id) {
        Employee caller = currentUser.get();
        if (caller.getId().equals(id)) {
            throw new BadRequestException("You cannot delete your own account");
        }
        Employee e = find(id);
        leaves.deleteByEmployeeId(id);
        payrolls.deleteByEmployeeId(id);
        performance.deleteByEmployeeId(id);
        history.deleteFor(id);
        employees.delete(e);
    }

    /** Sets (or replaces) this month's performance score for an employee. */
    public void recordPerformance(Long id, int score) {
        Employee e = find(id);
        String month = YearMonth.now().toString();
        PerformanceRecord record = performance.findByEmployeeIdAndRecordMonth(id, month).orElseGet(() -> {
            PerformanceRecord r = new PerformanceRecord();
            r.setEmployee(e);
            r.setRecordMonth(month);
            return r;
        });
        record.setScore(score);
        performance.save(record);
        history.log(e, "Performance score " + score + " recorded for " + month);
    }

    private void applyFields(Employee e, EmployeeRequest req, boolean owner) {
        e.setFullName(req.fullName().trim());
        e.setPhone(req.phone());
        e.setDepartment(req.department());
        e.setJobTitle(req.jobTitle().trim());
        e.setJoinDate(req.joinDate() != null ? req.joinDate() : LocalDate.now());
        if (req.active() != null) {
            e.setActive(req.active());
        }
        // Salary and role are owner-only fields; HR requests simply leave them unchanged.
        if (owner) {
            if (req.salary() != null) {
                e.setSalary(req.salary());
            }
            if (req.role() != null) {
                e.setRole(req.role());
            }
        }
    }

    private void checkPasswordStrength(String password) {
        if (password.length() < 6) {
            throw new BadRequestException("Password must be at least 6 characters");
        }
    }

    private Employee find(Long id) {
        return employees.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee " + id + " not found"));
    }

    private boolean isOwner(Employee e) {
        return e.getRole() == Role.OWNER;
    }
}
