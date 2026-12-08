package com.peopledesk.hrms.repository;

import com.peopledesk.hrms.entity.LeaveRequest;
import com.peopledesk.hrms.entity.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findAllByOrderByAppliedOnDescIdDesc();

    List<LeaveRequest> findByEmployeeIdOrderByAppliedOnDescIdDesc(Long employeeId);

    long countByStatus(LeaveStatus status);

    /** Counts leaves of a status that cover the given day (from <= day <= to). */
    long countByStatusAndFromDateLessThanEqualAndToDateGreaterThanEqual(
            LeaveStatus status, LocalDate fromLimit, LocalDate toLimit);

    void deleteByEmployeeId(Long employeeId);
}
