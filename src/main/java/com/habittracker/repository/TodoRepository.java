package com.habittracker.repository;

import com.habittracker.model.Todo;
import com.habittracker.model.TodoStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TodoRepository extends JpaRepository<Todo, Long> {
    List<Todo> findByUserIdAndStatus(Long userId, TodoStatus status);

    List<Todo> findByUserIdAndStatusInAndResolvedDate(Long userId, List<TodoStatus> statuses, LocalDate resolvedDate);
}
