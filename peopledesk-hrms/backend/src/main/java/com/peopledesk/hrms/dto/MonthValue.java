package com.peopledesk.hrms.dto;

/** One point on a monthly chart, for example month "2026-11" and value 87.0. */
public record MonthValue(String month, double value) {
}
