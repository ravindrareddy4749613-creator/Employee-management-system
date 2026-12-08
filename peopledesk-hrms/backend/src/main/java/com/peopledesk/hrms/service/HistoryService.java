package com.peopledesk.hrms.service;

import com.peopledesk.hrms.dto.HistoryResponse;
import com.peopledesk.hrms.entity.Employee;
import com.peopledesk.hrms.entity.EmployeeHistory;
import com.peopledesk.hrms.repository.EmployeeHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/** Writes and reads the timeline shown on an employee's profile. */
@Service
@RequiredArgsConstructor
public class HistoryService {

    private final EmployeeHistoryRepository histories;

    @Transactional
    public void log(Employee employee, String description) {
        log(employee, LocalDate.now(), description);
    }

    @Transactional
    public void log(Employee employee, LocalDate date, String description) {
        EmployeeHistory h = new EmployeeHistory();
        h.setEmployee(employee);
        h.setEventDate(date);
        h.setDescription(description);
        histories.save(h);
    }

    @Transactional(readOnly = true)
    public List<HistoryResponse> of(Long employeeId) {
        return histories.findByEmployeeIdOrderByEventDateDescIdDesc(employeeId).stream()
                .map(h -> new HistoryResponse(h.getEventDate(), h.getDescription()))
                .toList();
    }

    @Transactional
    public void deleteFor(Long employeeId) {
        histories.deleteByEmployeeId(employeeId);
    }
}
