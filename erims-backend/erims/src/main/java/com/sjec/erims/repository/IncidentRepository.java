package com.sjec.erims.repository;

import com.sjec.erims.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

    List<Incident> findAllByOrderByCreatedAtDesc();

    List<Incident> findByReportedByIdOrAssignedToIdOrderByCreatedAtDesc(
            Long reporterId, Long investigatorId);

    long countByStatusNot(IncidentStatus status);

    long countByStatus(IncidentStatus status);
}