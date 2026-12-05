package com.sjec.erims.controller;

import com.sjec.erims.dto.Dtos.*;
import com.sjec.erims.security.AuthUser;
import com.sjec.erims.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {
    private final TaskService tasks;

    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse create(@Valid @RequestBody TaskRequest r, @AuthenticationPrincipal AuthUser me) {
        return tasks.create(r, me.id());
    }

    @GetMapping
    public List<TaskResponse> list(@AuthenticationPrincipal AuthUser me) { return tasks.list(me); }

    @PatchMapping("/{id}/status")
    public TaskResponse status(@PathVariable Long id, @Valid @RequestBody TaskStatusRequest r, @AuthenticationPrincipal AuthUser me) {
        return tasks.updateStatus(id, r.status(), me);
    }
}
