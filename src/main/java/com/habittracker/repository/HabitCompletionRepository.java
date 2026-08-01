package com.habittracker.repository;

import com.habittracker.model.HabitCompletion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface HabitCompletionRepository extends JpaRepository<HabitCompletion, Long> {

    Optional<HabitCompletion> findByHabitIdAndDate(Long habitId, LocalDate date);

    List<HabitCompletion> findByHabitIdAndDateBetweenOrderByDateDesc(Long habitId, LocalDate start, LocalDate end);

    List<HabitCompletion> findByHabitIdOrderByDateDesc(Long habitId);
}
