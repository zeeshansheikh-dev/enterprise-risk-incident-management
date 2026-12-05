package com.sjec.erims.service;

import com.sjec.erims.domain.ComplianceControl;
import com.sjec.erims.domain.User;
import com.sjec.erims.dto.Dtos.ComplianceRequest;
import com.sjec.erims.dto.Dtos.ComplianceResponse;
import com.sjec.erims.exception.ApiException;
import com.sjec.erims.repository.ComplianceControlRepository;
import com.sjec.erims.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ComplianceService {
    private final ComplianceControlRepository controls;
    private final UserRepository users;
    private final AuditService audit;

    @Transactional
    public ComplianceResponse create(ComplianceRequest r, Long actorId) {
        ComplianceControl c = new ComplianceControl();
        apply(c, r);
        ComplianceControl saved = controls.save(c);
        audit.log(actorId, "COMPLIANCE", "CREATE", "Created control id=" + saved.getId() + " status=" + saved.getStatus());
        return ComplianceResponse.from(saved);
    }

    @Transactional
    public ComplianceResponse update(Long id, ComplianceRequest r, Long actorId) {
        ComplianceControl c = controls.findById(id).orElseThrow(() -> ApiException.notFound("Control not found"));
        apply(c, r);
        audit.log(actorId, "COMPLIANCE", "UPDATE", "Updated control id=" + id + " status=" + c.getStatus());
        return ComplianceResponse.from(c);
    }

    @Transactional(readOnly = true)
    public List<ComplianceResponse> list() {
        return controls.findAll().stream().map(ComplianceResponse::from).toList();
    }

    private void apply(ComplianceControl c, ComplianceRequest r) {
        User owner = users.findById(r.ownerId()).orElseThrow(() -> ApiException.badRequest("Control owner not found"));
        c.setControlName(r.controlName().trim());
        c.setDescription(r.description().trim());
        c.setOwner(owner);
        c.setStatus(r.status());
        c.setReviewDate(r.reviewDate());
    }
}
