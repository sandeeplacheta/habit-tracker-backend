package com.habittracker.controller;

import com.habittracker.dto.TodoRequest;
import com.habittracker.dto.TodoResponse;
import com.habittracker.security.UserPrincipal;
import com.habittracker.service.TodoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/todos")
@RequiredArgsConstructor
public class TodoController {

    private final TodoService todoService;

    @GetMapping
    public List<TodoResponse> listToday(@AuthenticationPrincipal UserPrincipal principal) {
        return todoService.listToday(principal.getId());
    }

    @PostMapping
    public TodoResponse create(@AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody TodoRequest request) {
        return todoService.create(principal.getId(), request);
    }

    @PostMapping("/{id}/complete")
    public TodoResponse complete(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        return todoService.complete(principal.getId(), id);
    }

    @PostMapping("/{id}/not-required")
    public TodoResponse markNotRequired(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        return todoService.markNotRequired(principal.getId(), id);
    }

    @PostMapping("/{id}/reopen")
    public TodoResponse reopen(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        return todoService.reopen(principal.getId(), id);
    }

    @DeleteMapping("/{id}")
    public void delete(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        todoService.delete(principal.getId(), id);
    }
}
