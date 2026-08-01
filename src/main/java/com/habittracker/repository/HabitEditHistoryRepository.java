package com.habittracker.repository;

import com.habittracker.model.HabitEditHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HabitEditHistoryRepository extends JpaRepository<HabitEditHistory, Long> {
    List<HabitEditHistory> findByHabitIdOrderByChangedAtDesc(Long habitId);
}
