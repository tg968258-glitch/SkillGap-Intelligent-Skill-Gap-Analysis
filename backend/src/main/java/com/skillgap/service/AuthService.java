package com.skillgap.service;

import com.skillgap.config.ApiException;
import com.skillgap.dto.Dtos.*;
import com.skillgap.model.User;
import com.skillgap.repo.UserRepository;
import com.skillgap.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public AuthResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
        }
        User user = new User();
        user.name = req.name().trim();
        user.email = email;
        user.passwordHash = encoder.encode(req.password());
        users.save(user);
        return new AuthResponse(jwt.generate(user.email, user.role), toDto(user));
    }

    public AuthResponse login(LoginRequest req) {
        User user = users.findByEmail(req.email().trim().toLowerCase())
                .filter(u -> encoder.matches(req.password(), u.passwordHash))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return new AuthResponse(jwt.generate(user.email, user.role), toDto(user));
    }

    @Transactional(readOnly = true)
    public User currentUser(Authentication auth) {
        return users.findByEmail(auth.getName())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    public static UserDto toDto(User u) {
        return new UserDto(u.id, u.name, u.email, u.role,
                u.targetRole == null ? null : u.targetRole.id,
                u.targetRole == null ? null : u.targetRole.name);
    }
}
