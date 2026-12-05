package com.sjec.erims.service;

import com.sjec.erims.domain.*;
import com.sjec.erims.dto.Dtos.*;
import com.sjec.erims.exception.ApiException;
import com.sjec.erims.repository.RiskRepository;
import com.sjec.erims.repository.TaskRepository;
import com.sjec.erims.repository.UserRepository;
import com.sjec.erims.security.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {
    private final TaskRepository tasks;
    private final RiskRepository risks;
    private final UserRepository users;
    private final AuditService audit;

    @Transactional
    public TaskResponse create(TaskRequest r, Long actorId) {
        Risk risk = risks.findById(r.riskId()).orElse(null);
        User assignee = users.findById(r.assigneeId()).orElse(null);
        if (risk == null || assignee == null) throw ApiException.notFound("Risk or assignee not found");
        if (!assignee.isActive()) throw ApiException.badRequest("Assignee account is disabled");
        MitigationTask t = new MitigationTask();
        t.setRisk(risk);
        t.setAssignedTo(assignee);
        t.setTitle(r.title().trim());
        t.setDescription(r.description());
        t.setPriority(r.priority());
        t.setDueDate(r.dueDate());
        t.setStatus(TaskStatus.PENDING);
        MitigationTask saved = tasks.save(t);
        if (risk.getStatus() == RiskStatus.IDENTIFIED || risk.getStatus() == RiskStatus.ASSESSED)
            risk.setStatus(RiskStatus.MITIGATING);
        audit.log(actorId, "TASK", "CREATE", "Assigned task id=" + saved.getId() + " (risk id=" + risk.getId() + ") to user id=" + assignee.getId());
        return TaskResponse.from(saved);
    }

    @Transactional
    public TaskResponse updateStatus(Long id, TaskStatus next, AuthUser me) {
        MitigationTask t = tasks.findById(id).orElseThrow(() -> ApiException.notFound("Task not found"));
        if (me.isEmployee() && !t.getAssignedTo().getId().equals(me.id()))
            throw ApiException.forbidden("Access denied: task not assigned to you");
        if (!t.getStatus().canMoveTo(next)) throw ApiException.badRequest("Invalid status transition");
        t.setStatus(next);
        if (next == TaskStatus.COMPLETED) t.setCompletedAt(Instant.now());
        audit.log(me.id(), "TASK", next == TaskStatus.COMPLETED ? "COMPLETE" : "UPDATE", "Task id=" + id + " status=" + next);
        return TaskResponse.from(t);
    }

    /** Employees see only their own tasks; managers and admins see all. */
    @Transactional(readOnly = true)
    public List<TaskResponse> list(AuthUser me) {
        List<MitigationTask> list = me.isEmployee()
                ? tasks.findByAssignedToIdOrderByDueDateAsc(me.id())
                : tasks.findAllByOrderByDueDateAsc();
        return list.stream().map(TaskResponse::from).toList();
    }
}
