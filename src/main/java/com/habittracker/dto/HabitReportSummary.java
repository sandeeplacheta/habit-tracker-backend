package com.habittracker.dto;

public record HabitReportSummary(
        Long habitId,
        String name,
        String icon,
        String color,
        int completedCount,
        int totalDays,
        int completionPercent
) {
}
