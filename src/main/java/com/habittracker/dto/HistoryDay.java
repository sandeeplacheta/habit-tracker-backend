package com.habittracker.dto;

import java.time.LocalDate;

public record HistoryDay(LocalDate date, boolean completed, Integer durationMinutes) {
}
