package com.habittracker.service;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class StreakCalculator {

    /**
     * Streak counts backward from today. If today isn't completed yet, counting
     * starts from yesterday instead so an in-progress day doesn't zero the streak.
     */
    public int currentStreak(List<LocalDate> completedDates, LocalDate today) {
        Set<LocalDate> dates = completedDates.stream().collect(Collectors.toSet());

        LocalDate cursor = dates.contains(today) ? today : today.minusDays(1);
        if (!dates.contains(cursor)) {
            return 0;
        }

        int streak = 0;
        while (dates.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }

    public int bestStreak(List<LocalDate> completedDates) {
        if (completedDates.isEmpty()) {
            return 0;
        }
        List<LocalDate> sorted = completedDates.stream().sorted().collect(Collectors.toList());

        int best = 1;
        int run = 1;
        for (int i = 1; i < sorted.size(); i++) {
            if (sorted.get(i - 1).plusDays(1).equals(sorted.get(i))) {
                run++;
            } else if (!sorted.get(i - 1).equals(sorted.get(i))) {
                run = 1;
            }
            best = Math.max(best, run);
        }
        return best;
    }
}
