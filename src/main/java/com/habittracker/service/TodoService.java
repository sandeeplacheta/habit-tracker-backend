package com.habittracker.service;

import com.habittracker.dto.TodoRequest;
import com.habittracker.dto.TodoResponse;
import com.habittracker.model.Todo;
import com.habittracker.model.TodoStatus;
import com.habittracker.model.User;
import com.habittracker.repository.TodoRepository;
import com.habittracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class TodoService {

    private final TodoRepository todoRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<TodoResponse> listToday(Long userId) {
        LocalDate today = LocalDate.now();
        List<Todo> pending = todoRepository.findByUserIdAndStatus(userId, TodoStatus.PENDING);
        List<Todo> resolvedToday = todoRepository.findByUserIdAndStatusInAndResolvedDate(
                userId, List.of(TodoStatus.DONE, TodoStatus.NOT_REQUIRED), today);

        return Stream.concat(pending.stream(), resolvedToday.stream())
                .sorted(Comparator.comparing(Todo::getCreatedDate))
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public TodoResponse create(Long userId, TodoRequest request) {
        User owner = userRepository.getReferenceById(userId);
        Todo todo = Todo.builder()
                .user(owner)
                .title(request.title())
                .status(TodoStatus.PENDING)
                .createdDate(LocalDate.now())
                .build();
        return toResponse(todoRepository.save(todo));
    }

    @Transactional
    public TodoResponse complete(Long userId, Long id) {
        return resolve(userId, id, TodoStatus.DONE);
    }

    @Transactional
    public TodoResponse markNotRequired(Long userId, Long id) {
        return resolve(userId, id, TodoStatus.NOT_REQUIRED);
    }

    private TodoResponse resolve(Long userId, Long id, TodoStatus status) {
        Todo todo = getTodoOrThrow(userId, id);
        todo.setStatus(status);
        todo.setResolvedDate(LocalDate.now());
        return toResponse(todoRepository.save(todo));
    }

    @Transactional
    public TodoResponse reopen(Long userId, Long id) {
        Todo todo = getTodoOrThrow(userId, id);
        todo.setStatus(TodoStatus.PENDING);
        todo.setResolvedDate(null);
        return toResponse(todoRepository.save(todo));
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Todo todo = getTodoOrThrow(userId, id);
        todoRepository.delete(todo);
    }

    private Todo getTodoOrThrow(Long userId, Long id) {
        return todoRepository.findById(id)
                .filter(t -> t.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Todo not found: " + id));
    }

    private TodoResponse toResponse(Todo todo) {
        return new TodoResponse(
                todo.getId(), todo.getTitle(), todo.getStatus().name(),
                todo.getCreatedDate(), todo.getResolvedDate()
        );
    }
}
