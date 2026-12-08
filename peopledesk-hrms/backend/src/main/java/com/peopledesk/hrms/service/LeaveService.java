package com.peopledesk.hrms.service;

import com.peopledesk.hrms.dto.LeaveApplyRequest;
import com.peopledesk.hrms.dto.LeaveResponse;
import com.peopledesk.hrms.entity.Employee;
import com.peopledesk.hrms.entity.LeaveRequest;
import com.peopledesk.hrms.entity.LeaveStatus;
import com.peopledesk.hrms.exception.BadRequestException;
import com.peopledesk.hrms.exception.ResourceNotFoundException;
import com.peopledesk.hrms.repository.LeaveRequestRepository;
import com.peopledesk.hrms.security.CurrentUser;
import com.peopledesk.hrms.util.DateUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Leave requests. The leave balance is deducted when a request becomes APPROVED
 * and given back if an approved request is later rejected, cancelled or deleted.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class LeaveService {

    private final LeaveRequestRepository leaves;
    private final HistoryService history;
    private final CurrentUser currentUser;

    @Transactional(readOnly = true)
    public List<LeaveResponse> findAll() {
        return leaves.findAllByOrderByAppliedOnDescIdDesc().stream().map(LeaveResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<LeaveResponse> findMine() {
        Long myId = currentUser.get().getId();
        return leaves.findByEmployeeIdOrderByAppliedOnDescIdDesc(myId).stream().map(LeaveResponse::from).toList();
    }

    public LeaveResponse apply(LeaveApplyRequest req) {
        Employee me = currentUser.get();
        if (req.toDate().isBefore(req.fromDate())) {
            throw new BadRequestException("The end date must be on or after the start date");
        }
        int days = DateUtils.countWeekdays(req.fromDate(), req.toDate());
        if (days < 1) {
            throw new BadRequestException("The selected dates fall only on weekends");
        }
        int available = me.balanceOf(req.type());
        if (available < days) {
            throw new BadRequestException("You only have " + available + " "
                    + req.type().name().toLowerCase() + " leave days left");
        }

        LeaveRequest l = new LeaveRequest();
        l.setEmployee(me);
        l.setType(req.type());
        l.setFromDate(req.fromDate());
        l.setToDate(req.toDate());
        l.setDays(days);
        l.setReason(req.reason().trim());
        l.setStatus(LeaveStatus.PENDING);
        l.setAppliedOn(LocalDate.now());
        return LeaveResponse.from(leaves.save(l));
    }

    /** OWNER or HR approves or rejects a request. */
    public LeaveResponse decide(Long id, LeaveStatus newStatus) {
        if (newStatus != LeaveStatus.APPROVED && newStatus != LeaveStatus.REJECTED) {
            throw new BadRequestException("Status must be APPROVED or REJECTED");
        }
        Employee decider = currentUser.get();
        LeaveRequest l = find(id);
        Employee applicant = l.getEmployee();

        if (applicant.getId().equals(decider.getId())) {
            throw new AccessDeniedException("You cannot decide your own leave request");
        }
        if (l.getStatus() == LeaveStatus.CANCELLED) {
            throw new BadRequestException("A cancelled request cannot be decided");
        }
        if (l.getStatus() == newStatus) {
            return LeaveResponse.from(l);
        }

        if (newStatus == LeaveStatus.APPROVED) {
            if (applicant.balanceOf(l.getType()) < l.getDays()) {
                throw new BadRequestException(applicant.getFullName() + " has only "
                        + applicant.balanceOf(l.getType()) + " " + l.getType().name().toLowerCase() + " days left");
            }
            applicant.changeBalance(l.getType(), -l.getDays());
        } else if (l.getStatus() == LeaveStatus.APPROVED) {
            applicant.changeBalance(l.getType(), l.getDays());
        }

        l.setStatus(newStatus);
        l.setDecidedBy(decider.getFullName());
        history.log(applicant, describe(l));
        return LeaveResponse.from(l);
    }

    /** An employee withdraws their own request while it is still pending. */
    public LeaveResponse cancel(Long id) {
        Employee me = currentUser.get();
        LeaveRequest l = find(id);
        if (!l.getEmployee().getId().equals(me.getId())) {
            throw new AccessDeniedException("You can only cancel your own requests");
        }
        if (l.getStatus() != LeaveStatus.PENDING) {
            throw new BadRequestException("Only pending requests can be cancelled");
        }
        l.setStatus(LeaveStatus.CANCELLED);
        return LeaveResponse.from(l);
    }

    /** OWNER only. */
    public void delete(Long id) {
        LeaveRequest l = find(id);
        if (l.getStatus() == LeaveStatus.APPROVED) {
            l.getEmployee().changeBalance(l.getType(), l.getDays());
        }
        leaves.delete(l);
    }

    private LeaveRequest find(Long id) {
        return leaves.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request " + id + " not found"));
    }

    private String describe(LeaveRequest l) {
        return l.getType().name().charAt(0) + l.getType().name().substring(1).toLowerCase()
                + " leave " + l.getStatus().name().toLowerCase()
                + " (" + l.getFromDate() + " to " + l.getToDate() + ")";
    }
}
