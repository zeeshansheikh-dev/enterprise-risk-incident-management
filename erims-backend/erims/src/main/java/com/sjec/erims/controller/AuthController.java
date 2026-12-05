package com.sjec.erims.controller;

import com.sjec.erims.dto.Dtos.*;
import com.sjec.erims.security.AuthUser;
import com.sjec.erims.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService auth;

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest r) { return auth.login(r); }

    @GetMapping("/me")
    public AuthUser me(@AuthenticationPrincipal AuthUser me) { return me; }
}
