package com.peopledesk.hrms.controller;

import com.peopledesk.hrms.dto.PayrollRequest;
import com.peopledesk.hrms.dto.PayrollResponse;
import com.peopledesk.hrms.service.PayrollService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payroll")
@RequiredArgsConstructor
public class PayrollController {

    private final PayrollService service;

    /** Anyone signed in can read their own payslips. */
    @GetMapping("/my")
    public List<PayrollResponse> mine() {
        return service.mine();
    }

    @GetMapping
    @PreAuthorize("hasRole('OWNER')")
    public List<PayrollResponse> forMonth(@RequestParam String month) {
        return service.forMonth(month);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('OWNER')")
    public PayrollResponse create(@Valid @RequestBody PayrollRequest request) {
        return service.create(request);
    }

    @PostMapping("/generate")
    @PreAuthorize("hasRole('OWNER')")
    public Map<String, Integer> generate(@RequestParam String month) {
        return Map.of("created", service.generate(month));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public PayrollResponse update(@PathVariable Long id, @Valid @RequestBody PayrollRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/pay")
    @PreAuthorize("hasRole('OWNER')")
    public PayrollResponse markPaid(@PathVariable Long id) {
        return service.markPaid(id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
