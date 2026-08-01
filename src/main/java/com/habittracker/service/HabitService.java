package com.habittracker.service;

import com.habittracker.dto.*;
import com.habittracker.model.Habit;
import com.habittracker.model.HabitCompletion;
import com.habittracker.model.HabitEditHistory;
import com.habittracker.model.User;
import com.habittracker.repository.HabitCompletionRepository;
import com.habittracker.repository.HabitEditHistoryRepository;
import com.habittracker.repository.HabitRepository;
import com.habittracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HabitService {

    private static final int OVERALL_STREAK_LOOKBACK_DAYS = 365;
    private static final Map<String, Integer> REPORT_PERIOD_DAYS = Map.of("week", 7, "month", 30);

    private final HabitRepository habitRepository;
    private final HabitCompletionRepository completionRepository;
    private final HabitEditHistoryRepository editHistoryRepository;
    private final UserRepository userRepository;
    private final StreakCalculator streakCalculator;

    @Transactional(readOnly = true)
    public List<HabitResponse> listHabits(Long userId) {
        return habitRepository.findByActiveTrueAndUserId(userId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public HabitResponse createHabit(Long userId, HabitRequest request) {
        User owner = userRepository.getReferenceById(userId);
        Habit habit = Habit.builder()
                .name(request.name())
                .icon(request.icon())
                .color(request.color())
                .goalMinutes(request.goalMinutes())
                .startDate(LocalDate.now())
                .active(true)
                .user(owner)
                .build();
        return toResponse(habitRepository.save(habit));
    }

    @Transactional
    public HabitResponse updateHabit(Long userId, Long id, HabitRequest request) {
        Habit habit = getHabitOrThrow(userId, id);
        Instant now = Instant.now();

        recordFieldChange(habit, "name", habit.getName(), request.name(), now);
        recordFieldChange(habit, "goalMinutes",
                habit.getGoalMinutes() == null ? null : habit.getGoalMinutes().toString(),
                request.goalMinutes() == null ? null : request.goalMinutes().toString(),
                now);

        habit.setName(request.name());
        habit.setIcon(request.icon());
        habit.setColor(request.color());
        habit.setGoalMinutes(request.goalMinutes());
        return toResponse(habitRepository.save(habit));
    }

    private void recordFieldChange(Habit habit, String field, String oldValue, String newValue, Instant changedAt) {
        if (Objects.equals(oldValue, newValue)) {
            return;
        }
        editHistoryRepository.save(HabitEditHistory.builder()
                .habit(habit)
                .field(field)
                .oldValue(oldValue)
                .newValue(newValue)
                .changedAt(changedAt)
                .build());
    }

    @Transactional(readOnly = true)
    public List<HabitEditHistoryEntry> getEditHistory(Long userId, Long id) {
        getHabitOrThrow(userId, id);
        return editHistoryRepository.findByHabitIdOrderByChangedAtDesc(id).stream()
                .map(h -> new HabitEditHistoryEntry(h.getField(), h.getOldValue(), h.getNewValue(), h.getChangedAt()))
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteHabit(Long userId, Long id) {
        Habit habit = getHabitOrThrow(userId, id);
        habit.setActive(false);
        habitRepository.save(habit);
    }

    @Transactional
    public HabitResponse completeHabit(Long userId, Long id, CompleteRequest request) {
        Habit habit = getHabitOrThrow(userId, id);
        LocalDate today = LocalDate.now();
        HabitCompletion completion = completionRepository.findByHabitIdAndDate(id, today)
                .orElseGet(() -> HabitCompletion.builder().habit(habit).date(today).build());
        completion.setCompleted(true);
        completion.setDurationMinutes(request == null ? null : request.durationMinutes());
        completionRepository.save(completion);
        return toResponse(habit);
    }

    @Transactional
    public HabitResponse uncompleteHabit(Long userId, Long id) {
        Habit habit = getHabitOrThrow(userId, id);
        LocalDate today = LocalDate.now();
        completionRepository.findByHabitIdAndDate(id, today)
                .ifPresent(c -> {
                    c.setCompleted(false);
                    completionRepository.save(c);
                });
        return toResponse(habit);
    }

    @Transactional
    public HabitResponse startActivity(Long userId, Long id) {
        Habit habit = getHabitOrThrow(userId, id);
        LocalDate today = LocalDate.now();
        HabitCompletion completion = completionRepository.findByHabitIdAndDate(id, today)
                .orElseGet(() -> HabitCompletion.builder().habit(habit).date(today).completed(false).build());
        if (completion.getStartedAt() == null) {
            completion.setStartedAt(Instant.now());
            completionRepository.save(completion);
        }
        return toResponse(habit);
    }

    @Transactional
    public HabitResponse stopActivity(Long userId, Long id) {
        Habit habit = getHabitOrThrow(userId, id);
        LocalDate today = LocalDate.now();
        HabitCompletion completion = completionRepository.findByHabitIdAndDate(id, today)
                .filter(c -> c.getStartedAt() != null)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "No activity in progress"));

        Instant now = Instant.now();
        int elapsedMinutes = (int) Duration.between(completion.getStartedAt(), now).toMinutes();
        int accumulated = (completion.getDurationMinutes() == null ? 0 : completion.getDurationMinutes()) + elapsedMinutes;

        completion.setDurationMinutes(accumulated);
        completion.setEndedAt(now);
        completion.setStartedAt(null);
        completion.setCompleted(true);
        completionRepository.save(completion);
        return toResponse(habit);
    }

    @Transactional(readOnly = true)
    public List<HistoryDay> getHistory(Long userId, Long id, int days) {
        getHabitOrThrow(userId, id);
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(days - 1L);
        Map<LocalDate, HabitCompletion> completionsByDate = completionRepository
                .findByHabitIdAndDateBetweenOrderByDateDesc(id, start, today).stream()
                .collect(Collectors.toMap(HabitCompletion::getDate, c -> c, (a, b) -> a));

        return start.datesUntil(today.plusDays(1))
                .map(date -> {
                    HabitCompletion c = completionsByDate.get(date);
                    boolean completed = c != null && c.isCompleted();
                    Integer durationMinutes = c == null ? null : c.getDurationMinutes();
                    return new HistoryDay(date, completed, durationMinutes);
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(Long userId) {
        List<HabitResponse> habits = listHabits(userId);
        int total = habits.size();
        int completed = (int) habits.stream().filter(HabitResponse::completedToday).count();
        int scorePercent = total == 0 ? 0 : Math.round(100f * completed / total);
        int overallStreak = calculateOverallStreak(userId, total);
        return new DashboardResponse(scorePercent, completed, total, overallStreak, habits);
    }

    private int calculateOverallStreak(Long userId, int totalActiveHabits) {
        if (totalActiveHabits == 0) {
            return 0;
        }
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(OVERALL_STREAK_LOOKBACK_DAYS - 1L);

        int streak = 0;
        LocalDate cursor = today;
        boolean todayComplete = isEveryHabitCompletedOn(userId, today, totalActiveHabits);
        if (!todayComplete) {
            cursor = today.minusDays(1);
        }
        while (!cursor.isBefore(start) && isEveryHabitCompletedOn(userId, cursor, totalActiveHabits)) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }

    private boolean isEveryHabitCompletedOn(Long userId, LocalDate date, int totalActiveHabits) {
        long completedCount = habitRepository.findByActiveTrueAndUserId(userId).stream()
                .filter(h -> completionRepository.findByHabitIdAndDate(h.getId(), date)
                        .map(HabitCompletion::isCompleted)
                        .orElse(false))
                .count();
        return completedCount == totalActiveHabits;
    }

    private HabitResponse toResponse(Habit habit) {
        List<LocalDate> completedDates = completionRepository.findByHabitIdOrderByDateDesc(habit.getId()).stream()
                .filter(HabitCompletion::isCompleted)
                .map(HabitCompletion::getDate)
                .collect(Collectors.toList());

        LocalDate today = LocalDate.now();
        boolean completedToday = completedDates.contains(today);
        int currentStreak = streakCalculator.currentStreak(completedDates, today);
        int bestStreak = streakCalculator.bestStreak(completedDates);

        HabitCompletion todayCompletion = completionRepository.findByHabitIdAndDate(habit.getId(), today).orElse(null);
        Instant activeSessionStartedAt = todayCompletion == null ? null : todayCompletion.getStartedAt();
        Integer todayDurationMinutes = todayCompletion == null ? null : todayCompletion.getDurationMinutes();

        return new HabitResponse(
                habit.getId(),
                habit.getName(),
                habit.getIcon(),
                habit.getColor(),
                habit.getGoalMinutes(),
                completedToday,
                currentStreak,
                bestStreak,
                activeSessionStartedAt,
                todayDurationMinutes
        );
    }

    @Transactional(readOnly = true)
    public ReportResponse getReport(Long userId, String period, Integer year, Integer month) {
        if (!REPORT_PERIOD_DAYS.containsKey(period)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown report period: " + period);
        }

        LocalDate today = LocalDate.now();
        LocalDate start;
        LocalDate end;
        if ("month".equals(period) && year != null && month != null) {
            LocalDate monthStart = LocalDate.of(year, month, 1);
            LocalDate monthEnd = monthStart.withDayOfMonth(monthStart.lengthOfMonth());
            start = monthStart;
            end = monthEnd.isAfter(today) ? today : monthEnd;
            if (end.isBefore(start)) {
                end = start;
            }
        } else {
            int rollingDays = REPORT_PERIOD_DAYS.get(period);
            end = today;
            start = today.minusDays(rollingDays - 1L);
        }
        int days = (int) (ChronoUnit.DAYS.between(start, end) + 1);
        List<Habit> activeHabits = habitRepository.findByActiveTrueAndUserId(userId);
        int totalHabits = activeHabits.size();

        Map<LocalDate, Integer> completedCountByDate = new HashMap<>();
        List<HabitReportSummary> habitBreakdown = new ArrayList<>();

        for (Habit habit : activeHabits) {
            Set<LocalDate> completedDates = completionRepository
                    .findByHabitIdAndDateBetweenOrderByDateDesc(habit.getId(), start, end).stream()
                    .filter(HabitCompletion::isCompleted)
                    .map(HabitCompletion::getDate)
                    .collect(Collectors.toSet());

            completedDates.forEach(date -> completedCountByDate.merge(date, 1, Integer::sum));

            int completedCount = completedDates.size();
            int habitPercent = Math.round(100f * completedCount / days);
            habitBreakdown.add(new HabitReportSummary(
                    habit.getId(), habit.getName(), habit.getIcon(), habit.getColor(),
                    completedCount, days, habitPercent
            ));
        }

        List<ReportDay> dailyBreakdown = start.datesUntil(end.plusDays(1))
                .map(date -> {
                    int completedCount = completedCountByDate.getOrDefault(date, 0);
                    int completionPercent = totalHabits == 0 ? 0 : Math.round(100f * completedCount / totalHabits);
                    return new ReportDay(date, completedCount, totalHabits, completionPercent);
                })
                .collect(Collectors.toList());

        int averageCompletionPercent = dailyBreakdown.isEmpty() ? 0 : Math.round(
                (float) dailyBreakdown.stream().mapToInt(ReportDay::completionPercent).sum() / dailyBreakdown.size());

        ReportDay best = dailyBreakdown.stream()
                .max(Comparator.comparingInt(ReportDay::completionPercent)
                        .thenComparing(ReportDay::date, Comparator.reverseOrder()))
                .orElse(null);

        return new ReportResponse(
                period,
                days,
                start,
                end,
                dailyBreakdown,
                averageCompletionPercent,
                best == null ? null : best.date(),
                best == null ? 0 : best.completionPercent(),
                habitBreakdown
        );
    }

    private Habit getHabitOrThrow(Long userId, Long id) {
        return habitRepository.findById(id)
                .filter(Habit::isActive)
                .filter(h -> h.getUser() != null && h.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Habit not found: " + id));
    }
}
