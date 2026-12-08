package com.peopledesk.hrms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A person who works at the company. Every login account is an Employee,
 * and the {@link Role} decides what that person is allowed to do.
 */
@Entity
@Table(name = "employees")
@Getter
@Setter
@NoArgsConstructor
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(length = 30)
    private String phone;

    @Column(length = 60)
    private String department;

    @Column(length = 80)
    private String jobTitle;

    private LocalDate joinDate;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal salary = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role = Role.EMPLOYEE;

    @Column(nullable = false)
    private boolean active = true;

    private int casualBalance = 12;
    private int sickBalance = 8;
    private int earnedBalance = 15;

    private int attendancePercent = 100;

    public int balanceOf(LeaveType type) {
        return switch (type) {
            case CASUAL -> casualBalance;
            case SICK -> sickBalance;
            case EARNED -> earnedBalance;
        };
    }

    public void changeBalance(LeaveType type, int delta) {
        switch (type) {
            case CASUAL -> casualBalance += delta;
            case SICK -> sickBalance += delta;
            case EARNED -> earnedBalance += delta;
        }
    }
}
