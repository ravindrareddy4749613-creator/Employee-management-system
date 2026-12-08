package com.peopledesk.hrms.security;

import com.peopledesk.hrms.entity.Employee;
import com.peopledesk.hrms.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/** Loads an employee by email so Spring Security can check the password and read the role. */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final EmployeeRepository employees;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Employee e = employees.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("No account for " + email));
        return User.withUsername(e.getEmail())
                .password(e.getPassword())
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + e.getRole().name())))
                .disabled(!e.isActive())
                .build();
    }
}
