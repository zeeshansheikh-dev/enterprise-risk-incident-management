package com.sjec.erims.repository;

import com.sjec.erims.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TaskRepository extends JpaRepository<MitigationTask, Long> {
    List<MitigationTask> findByAssignedToIdOrderByDueDateAsc(Long userId);
    List<MitigationTask> findAllByOrderByDueDateAsc();
    long countByStatus(TaskStatus status);
    long countByStatusNot(TaskStatus status);
}
