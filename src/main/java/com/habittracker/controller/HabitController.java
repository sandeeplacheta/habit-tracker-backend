package com.habittracker.controller;

import com.habittracker.dto.*;
import com.habittracker.security.UserPrincipal;
import com.habittracker.service.HabitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class HabitController {

    private final HabitService habitService;

    @GetMapping("/api/dashboard")
    public DashboardResponse dashboard(@AuthenticationPrincipal UserPrincipal principal) {
        return habitService.getDashboard(principal.getId());
    }

    @GetMapping("/api/habits")
    public List<HabitResponse> listHabits(@AuthenticationPrincipal UserPrincipal principal) {
        return habitService.listHabits(principal.getId());
    }

    @PostMapping("/api/habits")
    public HabitResponse createHabit(@AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody HabitRequest request) {
        return habitService.createHabit(principal.getId(), request);
    }

    @PutMapping("/api/habits/{id}")
    public HabitResponse updateHabit(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id, @Valid @RequestBody HabitRequest request) {
        return habitService.updateHabit(principal.getId(), id, request);
    }

    @DeleteMapping("/api/habits/{id}")
    public void deleteHabit(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        habitService.deleteHabit(principal.getId(), id);
    }

    @PostMapping("/api/habits/{id}/complete")
    public HabitResponse completeHabit(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id, @RequestBody(required = false) CompleteRequest request) {
        return habitService.completeHabit(principal.getId(), id, request);
    }

    @PostMapping("/api/habits/{id}/uncomplete")
    public HabitResponse uncompleteHabit(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        return habitService.uncompleteHabit(principal.getId(), id);
    }

    @PostMapping("/api/habits/{id}/start")
    public HabitResponse startActivity(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        return habitService.startActivity(principal.getId(), id);
    }

    @PostMapping("/api/habits/{id}/stop")
    public HabitResponse stopActivity(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        return habitService.stopActivity(principal.getId(), id);
    }

    @GetMapping("/api/habits/{id}/history")
    public List<HistoryDay> history(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id, @RequestParam(defaultValue = "30") int days) {
        return habitService.getHistory(principal.getId(), id, days);
    }

    @GetMapping("/api/habits/{id}/edit-history")
    public List<HabitEditHistoryEntry> editHistory(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        return habitService.getEditHistory(principal.getId(), id);
    }

    @GetMapping("/api/reports")
    public ReportResponse report(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "week") String period,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        Long targetUserId = principal.getId();
        if (userId != null && !userId.equals(principal.getId())) {
            boolean isAdmin = principal.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            if (!isAdmin) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only admins can view another user's report");
            }
            targetUserId = userId;
        }
        return habitService.getReport(targetUserId, period, year, month);
    }
}
