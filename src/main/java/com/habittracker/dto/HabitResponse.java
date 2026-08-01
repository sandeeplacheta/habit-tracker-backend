package com.habittracker.dto;

import java.time.Instant;

public record HabitResponse(
        Long id,
        String name,
        String icon,
        String color,
        Integer goalMinutes,
        boolean completedToday,
        int currentStreak,
        int bestStreak,
        Instant activeSessionStartedAt,
        Integer todayDurationMinutes
) {
}
