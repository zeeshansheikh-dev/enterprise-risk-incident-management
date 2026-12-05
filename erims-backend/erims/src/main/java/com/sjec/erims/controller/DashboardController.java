package com.sjec.erims.controller;

import com.sjec.erims.dto.Dtos.DashboardSummary;
import com.sjec.erims.security.AuthUser;
import com.sjec.erims.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboard;

    @GetMapping("/summary")
    public DashboardSummary summary(
            @AuthenticationPrincipal AuthUser me,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(a ->
                    a.getAuthority().equals("ROLE_ADMIN"));

        return dashboard.summary(me.id(), isAdmin);
    }

    @GetMapping("/heatmap")
    public int[][] heatMap() {
        return dashboard.heatMap();
    }
}