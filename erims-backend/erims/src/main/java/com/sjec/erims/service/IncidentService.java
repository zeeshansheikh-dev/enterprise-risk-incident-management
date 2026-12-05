package com.sjec.erims.service;

import com.sjec.erims.domain.*;
import com.sjec.erims.dto.Dtos.*;
import com.sjec.erims.exception.ApiException;
import com.sjec.erims.repository.IncidentRepository;
import com.sjec.erims.repository.RiskRepository;
import com.sjec.erims.repository.UserRepository;
import com.sjec.erims.security.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IncidentService {
    private final IncidentRepository incidents;
    private final RiskRepository risks;
    private final UserRepository users;
    private final AuditService audit;

    @Transactional
    public IncidentResponse report(IncidentRequest r, Long reporterId) {
        Risk linked = null;
        if (r.linkedRiskId() != null)
            linked = risks.findById(r.linkedRiskId()).orElseThrow(() -> ApiException.badRequest("Linked risk not found"));
        Incident i = new Incident();
        i.setTitle(r.title().trim());
        i.setDescription(r.description().trim());
        i.setCategory(r.category().trim());
        i.setSeverity(r.severity());
        i.setStatus(IncidentStatus.OPEN);
        i.setReportedBy(users.getReferenceById(reporterId));
        i.setLinkedRisk(linked);
        Incident saved = incidents.save(i);
        audit.log(reporterId, "INCIDENT", "CREATE", "Reported incident id=" + saved.getId() + " severity=" + saved.getSeverity());
        return IncidentResponse.from(saved);
    }

    /** Employees see incidents they reported or investigate; managers and admins see all. */
    @Transactional(readOnly = true)
    public List<IncidentResponse> list(AuthUser me) {
        List<Incident> list = me.isEmployee()
                ? incidents.findByReportedByIdOrAssignedToIdOrderByCreatedAtDesc(me.id(), me.id())
                : incidents.findAllByOrderByCreatedAtDesc();
        return list.stream().map(IncidentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public IncidentResponse get(Long id, AuthUser me) {
        Incident i = find(id);
        if (me.isEmployee() && !isInvolved(i, me.id())) throw ApiException.forbidden("Access denied");
        return IncidentResponse.from(i);
    }

    /** Assigning an investigator moves an OPEN incident to INVESTIGATING (see DFD P4.3). */
    @Transactional
    public IncidentResponse assignInvestigator(Long id, Long investigatorId, Long actorId) {
        Incident i = find(id);
        User inv = users.findById(investigatorId).orElseThrow(() -> ApiException.notFound("Incident or investigator not found"));
        if (!inv.isActive()) throw ApiException.badRequest("Investigator account is disabled");
        if (i.getStatus() != IncidentStatus.OPEN && i.getStatus() != IncidentStatus.INVESTIGATING)
            throw ApiException.badRequest("Investigator can only be assigned to an open or investigating incident");
        i.setAssignedTo(inv);
        if (i.getStatus() == IncidentStatus.OPEN) i.setStatus(IncidentStatus.INVESTIGATING);
        audit.log(actorId, "INCIDENT", "ASSIGN", "Incident id=" + id + " assigned to user id=" + investigatorId);
        return IncidentResponse.from(i);
    }

    @Transactional
    public IncidentResponse updateStatus(Long id, IncidentStatusRequest r, AuthUser me) {
        Incident i = find(id);
        IncidentStatus next = r.status();
        if (me.isEmployee()) {
            boolean isInvestigator = i.getAssignedTo() != null && i.getAssignedTo().getId().equals(me.id());
            if (!isInvestigator || next == IncidentStatus.CLOSED) throw ApiException.forbidden("Access denied");
        }
        if (!i.getStatus().canMoveTo(next)) throw ApiException.badRequest("Invalid status transition");
        if (next == IncidentStatus.INVESTIGATING && i.getAssignedTo() == null)
            throw ApiException.badRequest("Assign an investigator first");
        if (next == IncidentStatus.RESOLVED) {
            if (isBlank(r.correctiveAction()) || isBlank(r.resolutionNotes()))
                throw ApiException.badRequest("Corrective action and resolution details required");
            i.setCorrectiveAction(r.correctiveAction().trim());
            i.setResolutionNotes(r.resolutionNotes().trim());
            i.setResolvedAt(Instant.now());
        }
        if (next == IncidentStatus.CLOSED) i.setClosedAt(Instant.now());
        i.setStatus(next);
        String action = switch (next) { case RESOLVED -> "RESOLVE"; case CLOSED -> "CLOSE"; default -> "UPDATE"; };
        audit.log(me.id(), "INCIDENT", action, "Incident id=" + id + " status=" + next);
        return IncidentResponse.from(i);
    }

    private boolean isInvolved(Incident i, Long userId) {
        return i.getReportedBy().getId().equals(userId)
                || (i.getAssignedTo() != null && i.getAssignedTo().getId().equals(userId));
    }

    private boolean isBlank(String s) { return s == null || s.isBlank(); }

    private Incident find(Long id) {
        return incidents.findById(id).orElseThrow(() -> ApiException.notFound("Incident not found"));
    }
}
