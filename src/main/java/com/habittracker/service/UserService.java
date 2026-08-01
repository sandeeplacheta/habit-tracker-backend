package com.habittracker.service;

import com.habittracker.dto.AdminResetPasswordRequest;
import com.habittracker.dto.ChangePasswordRequest;
import com.habittracker.dto.CreateUserRequest;
import com.habittracker.dto.LoginRequest;
import com.habittracker.dto.LoginResponse;
import com.habittracker.dto.UpdateUserRequest;
import com.habittracker.dto.UserSummary;
import com.habittracker.model.Role;
import com.habittracker.model.User;
import com.habittracker.repository.UserRepository;
import com.habittracker.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .filter(User::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        String token = jwtService.generateToken(user.getUsername(), user.getRole().name());
        return new LoginResponse(token, user.getId(), user.getUsername(), user.getRole().name());
    }

    @Transactional
    public UserSummary createUser(CreateUserRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already taken: " + request.username());
        }

        User user = User.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .role(request.role() == null ? Role.USER : Role.valueOf(request.role()))
                .active(true)
                .build();

        return toSummary(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public List<UserSummary> listUsers() {
        return userRepository.findAllByOrderByUsernameAsc().stream()
                .map(this::toSummary)
                .collect(Collectors.toList());
    }

    @Transactional
    public void changeOwnPassword(Long userId, ChangePasswordRequest request) {
        User user = getUserOrThrow(userId);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    @Transactional
    public UserSummary updateUser(Long requestingAdminId, Long targetUserId, UpdateUserRequest request) {
        User target = getUserOrThrow(targetUserId);

        boolean isSelf = requestingAdminId.equals(targetUserId);
        if (isSelf && (!request.active() || !"ADMIN".equals(request.role()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "You can't deactivate or demote your own account");
        }

        if (!target.getUsername().equals(request.username()) && userRepository.existsByUsername(request.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already taken: " + request.username());
        }

        target.setUsername(request.username());
        target.setRole(Role.valueOf(request.role()));
        target.setActive(request.active());
        return toSummary(userRepository.save(target));
    }

    @Transactional
    public void resetPassword(Long targetUserId, AdminResetPasswordRequest request) {
        User target = getUserOrThrow(targetUserId);
        target.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(target);
    }

    private User getUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + userId));
    }

    private UserSummary toSummary(User user) {
        return new UserSummary(user.getId(), user.getUsername(), user.getRole().name(), user.isActive());
    }
}
