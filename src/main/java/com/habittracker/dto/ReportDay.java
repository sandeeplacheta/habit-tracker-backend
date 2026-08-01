package com.habittracker.dto;

import java.time.LocalDate;

public record ReportDay(LocalDate date, int completedCount, int totalHabits, int completionPercent) {
}
