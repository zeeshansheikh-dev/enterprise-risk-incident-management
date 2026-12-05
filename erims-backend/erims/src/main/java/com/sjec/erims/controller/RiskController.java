package com.sjec.erims.controller;

import com.sjec.erims.domain.RiskLevel;
import com.sjec.erims.domain.RiskStatus;
import com.sjec.erims.dto.Dtos.*;
import com.sjec.erims.security.AuthUser;
import com.sjec.erims.service.RiskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/risks")
@RequiredArgsConstructor
public class RiskController {
    private final RiskService risks;

    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public RiskResponse create(@Valid @RequestBody RiskRequest r, @AuthenticationPrincipal AuthUser me) {
        return risks.create(r, me.id());
    }

    @GetMapping
    public List<RiskResponse> search(@RequestParam(name = "keyword", required = false) String keyword,
                                     @RequestParam(name = "level", required = false) RiskLevel level,
                                     @RequestParam(name = "status", required = false) RiskStatus status,
                                     @RequestParam(name = "category", required = false) String category) {
        return risks.search(keyword, level, status, category);
    }

    @GetMapping("/{id}")
    public RiskResponse get(@PathVariable Long id) { return risks.get(id); }

    @PutMapping("/{id}/assessment")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public RiskResponse reassess(@PathVariable Long id, @Valid @RequestBody ReassessRequest r, @AuthenticationPrincipal AuthUser me) {
        return risks.reassess(id, r, me.id());
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public RiskResponse status(@PathVariable Long id, @Valid @RequestBody RiskStatusRequest r, @AuthenticationPrincipal AuthUser me) {
        return risks.updateStatus(id, r.status(), me.id());
    }
}
