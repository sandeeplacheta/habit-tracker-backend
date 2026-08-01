package com.habittracker.dto;

import jakarta.validation.constraints.NotBlank;

public record TodoRequest(@NotBlank String title) {
}
