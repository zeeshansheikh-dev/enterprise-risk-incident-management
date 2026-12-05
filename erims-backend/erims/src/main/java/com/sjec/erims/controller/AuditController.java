package com.sjec.erims.controller;

import com.sjec.erims.dto.Dtos.AuditResponse;
import com.sjec.erims.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AuditController {
    private final AuditService audit;

    @GetMapping
    public List<AuditResponse> search(
            @RequestParam(name = "userId", required = false) Long userId,
            @RequestParam(name = "module", required = false) String module,
            @RequestParam(name = "from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(name = "to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(name = "limit", defaultValue = "100") int limit) {
        return audit.search(userId, module, from, to, limit);
    }
}
