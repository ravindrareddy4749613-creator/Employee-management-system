package com.peopledesk.hrms.service;

import com.peopledesk.hrms.dto.LoginRequest;
import com.peopledesk.hrms.dto.LoginResponse;
import com.peopledesk.hrms.entity.Employee;
import com.peopledesk.hrms.exception.ResourceNotFoundException;
import com.peopledesk.hrms.repository.EmployeeRepository;
import com.peopledesk.hrms.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final EmployeeRepository employees;
    private final JwtUtil jwtUtil;

    public LoginResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        // Throws BadCredentialsException / DisabledException, which the GlobalExceptionHandler turns into 401 / 403.
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));

        Employee e = employees.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        String token = jwtUtil.generateToken(e.getEmail(), e.getRole().name());
        return new LoginResponse(token, e.getId(), e.getFullName(), e.getEmail(), e.getRole());
    }
}
