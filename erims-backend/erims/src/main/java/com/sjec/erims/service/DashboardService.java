package com.sjec.erims.service;

import com.sjec.erims.domain.*;
import com.sjec.erims.dto.Dtos.DashboardSummary;
import com.sjec.erims.dto.Dtos.AuditResponse;
import com.sjec.erims.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final RiskRepository risks;
    private final IncidentRepository incidents;
    private final TaskRepository tasks;
    private final ComplianceControlRepository controls;
    private final AuditService audit;

    @Transactional(readOnly = true)
    public DashboardSummary summary(Long userId, boolean isAdmin) {

        List<AuditResponse> recentActivities = isAdmin
                ? audit.recent(10)
                : audit.search(userId, null, null, null, 10);

        long openIncidents =
                incidents.countByStatusNot(IncidentStatus.CLOSED)
                - incidents.countByStatus(IncidentStatus.RESOLVED);

        return new DashboardSummary(
                risks.count(),
                risks.countByRiskLevel(RiskLevel.HIGH),
                risks.countByRiskLevel(RiskLevel.CRITICAL),
                openIncidents,
                tasks.countByStatus(TaskStatus.PENDING),
                tasks.countByStatus(TaskStatus.COMPLETED),
                controls.countByStatus(ComplianceStatus.COMPLIANT),
                controls.count(),
                recentActivities
        );
    }

    @Transactional(readOnly = true)
    public int[][] heatMap() {

        int[][] m = new int[5][5];

        for (Risk r : risks.findByStatusNot(RiskStatus.CLOSED)) {
            m[r.getProbability() - 1][r.getImpact() - 1]++;
        }

        return m;
    }
}