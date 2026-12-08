package com.peopledesk.hrms.repository;

import com.peopledesk.hrms.entity.EmployeeHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeHistoryRepository extends JpaRepository<EmployeeHistory, Long> {

    List<EmployeeHistory> findByEmployeeIdOrderByEventDateDescIdDesc(Long employeeId);

    void deleteByEmployeeId(Long employeeId);
}
