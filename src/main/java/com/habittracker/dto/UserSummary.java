package com.habittracker.dto;

public record UserSummary(
        Long id,
        String username,
        String role,
        boolean active
) {
}
