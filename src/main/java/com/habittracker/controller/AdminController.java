package com.habittracker.controller;

import com.habittracker.dto.AdminResetPasswordRequest;
import com.habittracker.dto.CreateUserRequest;
import com.habittracker.dto.UpdateUserRequest;
import com.habittracker.dto.UserSummary;
import com.habittracker.security.UserPrincipal;
import com.habittracker.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    @GetMapping("/users")
    public List<UserSummary> listUsers() {
        return userService.listUsers();
    }

    @PostMapping("/users")
    public UserSummary createUser(@Valid @RequestBody CreateUserRequest request) {
        return userService.createUser(request);
    }

    @PutMapping("/users/{id}")
    public UserSummary updateUser(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {
        return userService.updateUser(principal.getId(), id, request);
    }

    @PutMapping("/users/{id}/password")
    public void resetPassword(@PathVariable Long id, @Valid @RequestBody AdminResetPasswordRequest request) {
        userService.resetPassword(id, request);
    }
}
