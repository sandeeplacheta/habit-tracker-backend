package com.habittracker.config;

import com.habittracker.model.Habit;
import com.habittracker.model.Role;
import com.habittracker.model.User;
import com.habittracker.repository.HabitRepository;
import com.habittracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final HabitRepository habitRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.username:admin}")
    private String adminUsername;

    @Value("${app.admin.password:admin123}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(String... args) {
        User admin = userRepository.findByUsername(adminUsername).orElseGet(() -> {
            log.warn("Seeding default admin account '{}'. Change app.admin.password in production.", adminUsername);
            User created = User.builder()
                    .username(adminUsername)
                    .password(passwordEncoder.encode(adminPassword))
                    .role(Role.ADMIN)
                    .active(true)
                    .build();
            return userRepository.save(created);
        });

        for (Habit orphan : habitRepository.findByUserIsNull()) {
            orphan.setUser(admin);
            habitRepository.save(orphan);
        }
    }
}
