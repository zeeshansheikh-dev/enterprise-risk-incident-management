package com.sjec.erims.repository;

import com.sjec.erims.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplianceControlRepository extends JpaRepository<ComplianceControl, Long> {
    long countByStatus(ComplianceStatus status);
}
