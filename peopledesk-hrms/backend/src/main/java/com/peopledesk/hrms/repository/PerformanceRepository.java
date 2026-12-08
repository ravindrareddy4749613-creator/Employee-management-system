package com.peopledesk.hrms.repository;

import com.peopledesk.hrms.entity.PerformanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PerformanceRepository extends JpaRepository<PerformanceRecord, Long> {

    List<PerformanceRecord> findByEmployeeIdAndRecordMonthIn(Long employeeId, Collection<String> recordMonths);

    List<PerformanceRecord> findByRecordMonthIn(Collection<String> recordMonths);

    Optional<PerformanceRecord> findByEmployeeIdAndRecordMonth(Long employeeId, String recordMonth);

    void deleteByEmployeeId(Long employeeId);
}
