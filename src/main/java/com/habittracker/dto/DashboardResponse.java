package com.habittracker.dto;

import java.util.List;

public record DashboardResponse(
        int todayScorePercent,
        int completedCount,
        int totalCount,
        int overallStreak,
        List<HabitResponse> habits
) {
}
