package com.habittracker.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "habits")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Habit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String icon;

    private String color;

    private Integer goalMinutes;

    @Column(nullable = false)
    private LocalDate startDate;

    @Builder.Default
    private boolean active = true;

    // Nullable at the DB level on purpose: ddl-auto=update must be able to add this
    // column to a table that already has rows. DataInitializer backfills any nulls
    // to the seeded admin on boot, and application code treats it as required.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}
