package com.habittracker.dto;

import java.time.Instant;

public record HabitEditHistoryEntry(
        String field,
        String oldValue,
        String newValue,
        Instant changedAt
) {
}
