package com.peopledesk.hrms.repository;

import com.peopledesk.hrms.entity.Holiday;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface HolidayRepository extends JpaRepository<Holiday, Long> {

    List<Holiday> findAllByOrderByDateAsc();

    Optional<Holiday> findFirstByDateGreaterThanEqualOrderByDateAsc(LocalDate date);
}
