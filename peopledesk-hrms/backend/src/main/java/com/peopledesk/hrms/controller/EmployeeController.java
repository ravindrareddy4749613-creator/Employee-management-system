package com.peopledesk.hrms.controller;

import com.peopledesk.hrms.dto.EmployeeRequest;
import com.peopledesk.hrms.dto.EmployeeResponse;
import com.peopledesk.hrms.dto.HistoryResponse;
import com.peopledesk.hrms.dto.PerformanceRequest;
import com.peopledesk.hrms.dto.PasswordChangeRequest;
import com.peopledesk.hrms.dto.ProfileRequest;
import com.peopledesk.hrms.service.EmployeeService;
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
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService service;

    // ---- every signed-in person: their own profile ----

    @GetMapping("/me")
    public EmployeeResponse me() {
        return service.me();
    }

    @PutMapping("/me")
    public EmployeeResponse updateMyProfile(@Valid @RequestBody ProfileRequest request) {
        return service.updateMyProfile(request.fullName(), request.phone());
    }

    @PutMapping("/me/password")
    public ResponseEntity<Void> changeMyPassword(@Valid @RequestBody PasswordChangeRequest request) {
        service.changeMyPassword(request.currentPassword(), request.newPassword());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me/history")
    public List<HistoryResponse> myHistory() {
        return service.myHistory();
    }

    // ---- OWNER and HR: manage employees ----

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER','HR')")
    public List<EmployeeResponse> all() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','HR')")
    public EmployeeResponse one(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/{id}/history")
    @PreAuthorize("hasAnyRole('OWNER','HR')")
    public List<HistoryResponse> history(@PathVariable Long id) {
        return service.history(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('OWNER','HR')")
    public EmployeeResponse create(@Valid @RequestBody EmployeeRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','HR')")
    public EmployeeResponse update(@PathVariable Long id, @Valid @RequestBody EmployeeRequest request) {
        return service.update(id, request);
    }

    @PutMapping("/{id}/performance")
    @PreAuthorize("hasAnyRole('OWNER','HR')")
    public ResponseEntity<Void> recordPerformance(@PathVariable Long id,
                                                  @Valid @RequestBody PerformanceRequest request) {
        service.recordPerformance(id, request.score());
        return ResponseEntity.noContent().build();
    }

    // ---- OWNER only ----

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
