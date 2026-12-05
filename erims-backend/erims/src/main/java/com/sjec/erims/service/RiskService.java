package com.sjec.erims.service;

import com.sjec.erims.domain.*;
import com.sjec.erims.dto.Dtos.*;
import com.sjec.erims.exception.ApiException;
import com.sjec.erims.repository.RiskRepository;
import com.sjec.erims.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RiskService {
    private final RiskRepository risks;
    private final UserRepository users;
    private final AuditService audit;

    @Transactional
    public RiskResponse create(RiskRequest r, Long actorId) {
        User owner = users.findById(r.ownerId()).orElseThrow(() -> ApiException.badRequest("Risk owner not found"));
        int score = RiskScoring.calculateScore(r.probability(), r.impact());
        Risk risk = new Risk();
        risk.setTitle(r.title().trim());
        risk.setDescription(r.description().trim());
        risk.setCategory(r.category().trim());
        risk.setProbability(r.probability());
        risk.setImpact(r.impact());
        risk.setRiskScore(score);
        risk.setRiskLevel(RiskScoring.classify(score));
        risk.setStatus(RiskStatus.IDENTIFIED);
        risk.setOwner(owner);
        risk.setReviewDate(r.reviewDate());
        Risk saved = risks.save(risk);
        audit.log(actorId, "RISK", "CREATE", "Created risk id=" + saved.getId() + " score=" + score + " level=" + saved.getRiskLevel());
        return RiskResponse.from(saved);
    }

    @Transactional
    public RiskResponse reassess(Long id, ReassessRequest r, Long actorId) {
        Risk risk = find(id);
        if (risk.getStatus() == RiskStatus.CLOSED) throw ApiException.badRequest("A closed risk cannot be reassessed");
        int score = RiskScoring.calculateScore(r.probability(), r.impact());
        risk.setProbability(r.probability());
        risk.setImpact(r.impact());
        risk.setRiskScore(score);
        risk.setRiskLevel(RiskScoring.classify(score));
        if (risk.getStatus() == RiskStatus.IDENTIFIED) risk.setStatus(RiskStatus.ASSESSED);
        audit.log(actorId, "RISK", "UPDATE", "Reassessed risk id=" + id + " score=" + score + " level=" + risk.getRiskLevel());
        return RiskResponse.from(risk);
    }

    @Transactional
    public RiskResponse updateStatus(Long id, RiskStatus status, Long actorId) {
        Risk risk = find(id);
        risk.setStatus(status);
        audit.log(actorId, "RISK", status == RiskStatus.CLOSED ? "CLOSE" : "UPDATE", "Risk id=" + id + " status=" + status);
        return RiskResponse.from(risk);
    }

    @Transactional(readOnly = true)
    public RiskResponse get(Long id) { return RiskResponse.from(find(id)); }

    /** Filters are all optional; results are sorted by score, highest first. */
    @Transactional(readOnly = true)
    public List<RiskResponse> search(String keyword, RiskLevel level, RiskStatus status, String category) {
        Specification<Risk> spec = (root, q, cb) -> {
            List<Predicate> p = new ArrayList<>();
            if (keyword != null && !keyword.isBlank()) {
                String like = "%" + keyword.trim().toLowerCase() + "%";
                p.add(cb.or(cb.like(cb.lower(root.get("title")), like), cb.like(cb.lower(root.get("description")), like)));
            }
            if (level != null) p.add(cb.equal(root.get("riskLevel"), level));
            if (status != null) p.add(cb.equal(root.get("status"), status));
            if (category != null && !category.isBlank()) p.add(cb.equal(cb.lower(root.get("category")), category.trim().toLowerCase()));
            return cb.and(p.toArray(new Predicate[0]));
        };
        return risks.findAll(spec, Sort.by(Sort.Direction.DESC, "riskScore")).stream().map(RiskResponse::from).toList();
    }

    private Risk find(Long id) {
        return risks.findById(id).orElseThrow(() -> ApiException.notFound("Risk not found"));
    }
}
