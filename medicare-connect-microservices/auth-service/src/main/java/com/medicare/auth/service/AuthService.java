package com.medicare.auth.service;

import com.medicare.auth.dto.*;
import com.medicare.auth.model.Role;
import com.medicare.auth.model.User;
import com.medicare.auth.repository.UserRepository;
import com.medicare.auth.security.JwtService;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest request) {
        userRepository.findByEmail(request.email()).ifPresent(user -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        });

        User user = userRepository.save(User.builder()
                .fullName(request.fullName())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .phoneNumber(request.phoneNumber())
                .role(request.role())
                .enabled(true)
                .build());

        return new AuthResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole().name(), jwtService.generateToken(user));
    }

    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        if (!user.isEnabled() || !passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        return new AuthResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole().name(), jwtService.generateToken(user));
    }

    public TokenValidationResponse validate(String bearerToken) {
        try {
            String token = bearerToken.replace("Bearer ", "");
            Claims claims = jwtService.extractAllClaims(token);
            return new TokenValidationResponse(
                    Long.valueOf(String.valueOf(claims.get("userId"))),
                    claims.getSubject(),
                    String.valueOf(claims.get("fullName")),
                    String.valueOf(claims.get("role")),
                    true
            );
        } catch (Exception ex) {
            return new TokenValidationResponse(null, null, null, null, false);
        }
    }

    public UserSummaryResponse summary() {
        return new UserSummaryResponse(
                userRepository.countByRole(Role.DOCTOR),
                userRepository.countByRole(Role.PATIENT),
                userRepository.countByRole(Role.ADMIN)
        );
    }

    public List<UserListResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(u -> new UserListResponse(u.getId(), u.getFullName(), u.getEmail(), u.getPhoneNumber(), u.getRole().name(), u.isEnabled()))
                .toList();
    }

    public User findUserById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }
}