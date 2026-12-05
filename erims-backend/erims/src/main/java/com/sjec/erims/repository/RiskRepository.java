package com.sjec.erims.repository;

import com.sjec.erims.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;

public interface RiskRepository extends JpaRepository<Risk, Long>, JpaSpecificationExecutor<Risk> {
    long countByRiskLevel(RiskLevel level);
    List<Risk> findByStatusNot(RiskStatus status);
}
