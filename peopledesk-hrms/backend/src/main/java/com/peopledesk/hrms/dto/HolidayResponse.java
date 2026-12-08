package com.peopledesk.hrms.dto;

import com.peopledesk.hrms.entity.Holiday;
import com.peopledesk.hrms.entity.HolidayType;

import java.time.LocalDate;

public record HolidayResponse(Long id, String name, LocalDate date, HolidayType type) {

    public static HolidayResponse from(Holiday h) {
        return new HolidayResponse(h.getId(), h.getName(), h.getDate(), h.getType());
    }
}
