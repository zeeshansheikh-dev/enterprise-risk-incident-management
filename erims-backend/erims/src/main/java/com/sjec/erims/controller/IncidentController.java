package com.sjec.erims.controller;

import com.sjec.erims.dto.Dtos.*;
import com.sjec.erims.security.AuthUser;
import com.sjec.erims.service.IncidentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/incidents")
@RequiredArgsConstructor
public class IncidentController {
    private final IncidentService incidents;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IncidentResponse report(@Valid @RequestBody IncidentRequest r, @AuthenticationPrincipal AuthUser me) {
        return incidents.report(r, me.id());
    }

    @GetMapping
    public List<IncidentResponse> list(@AuthenticationPrincipal AuthUser me) { return incidents.list(me); }

    @GetMapping("/{id}")
    public IncidentResponse get(@PathVariable Long id, @AuthenticationPrincipal AuthUser me) { return incidents.get(id, me); }

    @PatchMapping("/{id}/investigator")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public IncidentResponse assign(@PathVariable Long id, @Valid @RequestBody AssignInvestigatorRequest r, @AuthenticationPrincipal AuthUser me) {
        return incidents.assignInvestigator(id, r.investigatorId(), me.id());
    }

    @PatchMapping("/{id}/status")
    public IncidentResponse status(@PathVariable Long id, @Valid @RequestBody IncidentStatusRequest r, @AuthenticationPrincipal AuthUser me) {
        return incidents.updateStatus(id, r, me);
    }
}
