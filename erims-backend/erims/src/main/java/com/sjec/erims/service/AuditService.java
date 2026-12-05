package com.sjec.erims.service;

import com.sjec.erims.domain.AuditLog;
import com.sjec.erims.dto.Dtos.AuditResponse;
import com.sjec.erims.repository.AuditLogRepository;
import com.sjec.erims.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditService {
    private final AuditLogRepository repo;
    private final UserRepository users;

    /** Records one audit event. userId may be null (e.g. failed login). Never pass secrets in details. */
    public void log(Long userId, String module, String action, String details) {
        AuditLog a = new AuditLog();
        if (userId != null) a.setUser(users.getReferenceById(userId));
        a.setModule(module);
        a.setAction(action);
        a.setDetails(details);
        repo.save(a);
    }

    public List<AuditResponse> search(Long userId, String module, LocalDate from, LocalDate to, int limit) {
        Specification<AuditLog> spec = (root, q, cb) -> {
            List<Predicate> p = new ArrayList<>();
            if (userId != null) p.add(cb.equal(root.get("user").get("id"), userId));
            if (module != null && !module.isBlank()) p.add(cb.equal(root.get("module"), module.trim().toUpperCase()));
            if (from != null) p.add(cb.greaterThanOrEqualTo(root.get("timestamp"), from.atStartOfDay(ZoneOffset.UTC).toInstant()));
            if (to != null) p.add(cb.lessThan(root.get("timestamp"), to.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant()));
            return cb.and(p.toArray(new Predicate[0]));
        };
        PageRequest page = PageRequest.of(0, Math.max(1, Math.min(limit, 500)), Sort.by(Sort.Direction.DESC, "timestamp"));
        return repo.findAll(spec, page).stream().map(AuditResponse::from).toList();
    }

    public List<AuditResponse> recent(int n) {
        return repo.findTop10ByOrderByTimestampDesc().stream().limit(n).map(AuditResponse::from).toList();
    }
}
