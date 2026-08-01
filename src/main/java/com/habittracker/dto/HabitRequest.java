package com.habittracker.dto;

import jakarta.validation.constraints.NotBlank;

public record HabitRequest(
        @NotBlank String name,
        String icon,
        String color,
        Integer goalMinutes
) {
}
