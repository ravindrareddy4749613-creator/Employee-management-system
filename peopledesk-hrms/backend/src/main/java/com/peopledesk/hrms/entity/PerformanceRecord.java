package com.peopledesk.hrms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Monthly performance score (0-100) plus how the employee's working hours were split. */
@Entity
@Table(name = "performance_records",
        uniqueConstraints = @UniqueConstraint(columnNames = {"employee_id", "record_month"}))
@Getter
@Setter
@NoArgsConstructor
public class PerformanceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id")
    private Employee employee;

    @Column(name = "record_month", nullable = false, length = 7)
    private String recordMonth;

    @Column(nullable = false)
    private int score;

    private int projectHours;
    private int meetingHours;
    private int trainingHours;
    private int supportHours;
}
