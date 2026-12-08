package com.peopledesk.hrms.dto;

import java.time.LocalDate;

public record HistoryResponse(LocalDate date, String description) {
}
