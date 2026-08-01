package com.habittracker.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "habit_completions", uniqueConstraints = @UniqueConstraint(columnNames = {"habit_id", "date"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HabitCompletion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "habit_id", nullable = false)
    private Habit habit;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private boolean completed;

    // Accumulated minutes for this day, built up across possibly multiple start/stop
    // sessions (or set directly by the manual "just mark done" complete endpoint).
    private Integer durationMinutes;

    // Non-null while a start/stop session is in progress; null once stopped.
    private Instant startedAt;

    // Timestamp of the most recent stop.
    private Instant endedAt;
}
