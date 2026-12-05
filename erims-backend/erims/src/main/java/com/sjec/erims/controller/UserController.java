package com.sjec.erims.controller;

import com.sjec.erims.dto.Dtos.*;
import com.sjec.erims.security.AuthUser;
import com.sjec.erims.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class UserController {
    private final UserService users;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody CreateUserRequest r, @AuthenticationPrincipal AuthUser me) {
        return users.create(r, me.id());
    }

    @GetMapping
    public List<UserResponse> list() { return users.list(); }

    @PatchMapping("/{id}/active")
    public UserResponse setActive(@PathVariable Long id, @RequestBody ActiveRequest r, @AuthenticationPrincipal AuthUser me) {
        return users.setActive(id, r.active(), me.id());
    }

    @PatchMapping("/{id}/role")
    public UserResponse setRole(@PathVariable Long id, @Valid @RequestBody RoleRequest r, @AuthenticationPrincipal AuthUser me) {
        return users.setRole(id, r.role(), me.id());
    }
}
