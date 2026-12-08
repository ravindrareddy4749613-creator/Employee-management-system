package com.peopledesk.hrms.repository;

import com.peopledesk.hrms.entity.Payroll;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface PayrollRepository extends JpaRepository<Payroll, Long> {

    List<Payroll> findByPayMonthOrderByEmployeeFullNameAsc(String payMonth);

    List<Payroll> findByEmployeeIdOrderByPayMonthDesc(Long employeeId);

    List<Payroll> findByPayMonthIn(Collection<String> payMonths);

    List<Payroll> findByEmployeeIdAndPayMonthIn(Long employeeId, Collection<String> payMonths);

    boolean existsByEmployeeIdAndPayMonth(Long employeeId, String payMonth);

    void deleteByEmployeeId(Long employeeId);
}
