package com.sjec.erims.service;

import com.sjec.erims.domain.User;
import com.sjec.erims.dto.Dtos.LoginRequest;
import com.sjec.erims.dto.Dtos.LoginResponse;
import com.sjec.erims.exception.ApiException;
import com.sjec.erims.repository.UserRepository;
import com.sjec.erims.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final AuditService audit;

    public LoginResponse login(LoginRequest r) {
        String email = r.email().trim().toLowerCase();
        User u = users.findByEmail(email).orElse(null);
        if (u == null || !encoder.matches(r.password(), u.getPasswordHash())) {
            String shown = email.length() > 100 ? email.substring(0, 100) : email;
            audit.log(null, "AUTH", "LOGIN_FAILED", "Failed login attempt for " + shown);
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        if (!u.isActive()) throw new ApiException(HttpStatus.FORBIDDEN, "Account is disabled");
        String token = jwt.generate(u.getId(), u.getRole().getName());
        audit.log(u.getId(), "AUTH", "LOGIN_SUCCESS", "User logged in");
        return new LoginResponse(token, u.getRole().getName(), u.getUsername());
    }
}
