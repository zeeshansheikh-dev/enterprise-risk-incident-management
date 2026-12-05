package com.sjec.erims.controller;

import com.sjec.erims.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** Lightweight user list (id + username) so managers can pick owners/assignees without admin rights. */
@RestController
@RequestMapping("/api/directory")
@RequiredArgsConstructor
public class DirectoryController {
    private final UserService users;

    public record Entry(Long id, String username, String role) {}

    @GetMapping
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public List<Entry> list() {
        return users.list().stream().filter(u -> u.active()).map(u -> new Entry(u.id(), u.username(), u.role())).toList();
    }
}
