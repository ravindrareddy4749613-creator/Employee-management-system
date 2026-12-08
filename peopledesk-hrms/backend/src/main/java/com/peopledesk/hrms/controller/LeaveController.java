package com.peopledesk.hrms.controller;

import com.peopledesk.hrms.dto.LeaveApplyRequest;
import com.peopledesk.hrms.dto.LeaveResponse;
import com.peopledesk.hrms.dto.LeaveStatusRequest;
import com.peopledesk.hrms.service.LeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER','HR')")
    public List<LeaveResponse> all() {
        return service.findAll();
    }

    @GetMapping("/my")
    public List<LeaveResponse> mine() {
        return service.findMine();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeaveResponse apply(@Valid @RequestBody LeaveApplyRequest request) {
        return service.apply(request);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('OWNER','HR')")
    public LeaveResponse decide(@PathVariable Long id, @Valid @RequestBody LeaveStatusRequest request) {
        return service.decide(id, request.status());
    }

    @PutMapping("/{id}/cancel")
    public LeaveResponse cancel(@PathVariable Long id) {
        return service.cancel(id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
