package com.habittracker.dto;

import java.time.LocalDate;

public record TodoResponse(
        Long id,
        String title,
        String status,
        LocalDate createdDate,
        LocalDate resolvedDate
) {
}
