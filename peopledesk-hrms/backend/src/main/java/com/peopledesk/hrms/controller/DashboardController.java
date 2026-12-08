package com.peopledesk.hrms.controller;

import com.peopledesk.hrms.dto.AdminDashboard;
import com.peopledesk.hrms.dto.EmployeeDashboard;
import com.peopledesk.hrms.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService service;

    @GetMapping("/admin")
    @PreAuthorize("hasAnyRole('OWNER','HR')")
    public AdminDashboard admin() {
        return service.admin();
    }

    @GetMapping("/employee")
    public EmployeeDashboard employee() {
        return service.employee();
    }
}
