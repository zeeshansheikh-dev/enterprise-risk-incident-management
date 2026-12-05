package com.sjec.erims.controller;

import com.sjec.erims.dto.Dtos.*;
import com.sjec.erims.security.AuthUser;
import com.sjec.erims.service.ComplianceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/compliance")
@RequiredArgsConstructor
public class ComplianceController {
    private final ComplianceService compliance;

    @GetMapping
    public List<ComplianceResponse> list() { return compliance.list(); }

    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ComplianceResponse create(@Valid @RequestBody ComplianceRequest r, @AuthenticationPrincipal AuthUser me) {
        return compliance.create(r, me.id());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public ComplianceResponse update(@PathVariable Long id, @Valid @RequestBody ComplianceRequest r, @AuthenticationPrincipal AuthUser me) {
        return compliance.update(id, r, me.id());
    }
}
