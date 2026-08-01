package com.habittracker.dto;

import java.time.LocalDate;
import java.util.List;

public record ReportResponse(
        String period,
        int days,
        LocalDate startDate,
        LocalDate endDate,
        List<ReportDay> dailyBreakdown,
        int averageCompletionPercent,
        LocalDate bestDay,
        int bestDayPercent,
        List<HabitReportSummary> habitBreakdown
) {
}
