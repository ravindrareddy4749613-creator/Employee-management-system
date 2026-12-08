package com.peopledesk.hrms.security;

import com.peopledesk.hrms.entity.Employee;
import com.peopledesk.hrms.exception.ResourceNotFoundException;
import com.peopledesk.hrms.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Gives services easy access to the employee who is making the current request. */
@Component
@RequiredArgsConstructor
public class CurrentUser {

    private final EmployeeRepository employees;

    public Employee get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return employees.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Signed-in user no longer exists"));
    }
}
