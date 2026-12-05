package com.sjec.erims.dto;

import com.sjec.erims.domain.*;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** All request/response objects in one place. */
public final class Dtos {
    private Dtos() {}

    private static final String P_I = "Probability and impact must be between 1 and 5";

    // ---------- auth / users ----------
    public record LoginRequest(
            @NotBlank(message = "Email and password required") String email,
            @NotBlank(message = "Email and password required") String password) {}

    public record LoginResponse(String token, String role, String name) {}

    public record CreateUserRequest(
            @NotBlank(message = "All fields are mandatory") @Size(max = 50) String username,
            @NotBlank(message = "All fields are mandatory") @Email(message = "Invalid email format") @Size(max = 100) String email,
            @NotBlank(message = "All fields are mandatory") @Size(min = 8, message = "Password too short") String password,
            @NotBlank(message = "All fields are mandatory") String role) {}

    public record ActiveRequest(boolean active) {}

    public record RoleRequest(@NotBlank(message = "Role is required") String role) {}

    public record UserResponse(Long id, String username, String email, String role, boolean active, Instant createdAt) {
        public static UserResponse from(User u) {
            return new UserResponse(u.getId(), u.getUsername(), u.getEmail(), u.getRole().getName(), u.isActive(), u.getCreatedAt());
        }
    }

    // ---------- risks ----------
    public record RiskRequest(
            @NotBlank(message = "Missing required risk field") @Size(max = 150) String title,
            @NotBlank(message = "Missing required risk field") String description,
            @NotBlank(message = "Missing required risk field") @Size(max = 50) String category,
            @Min(value = 1, message = P_I) @Max(value = 5, message = P_I) int probability,
            @Min(value = 1, message = P_I) @Max(value = 5, message = P_I) int impact,
            @NotNull(message = "Missing required risk field") Long ownerId,
            @NotNull(message = "Missing required risk field")
            @FutureOrPresent(message = "Review date cannot be in the past") LocalDate reviewDate) {}

    public record ReassessRequest(
            @Min(value = 1, message = P_I) @Max(value = 5, message = P_I) int probability,
            @Min(value = 1, message = P_I) @Max(value = 5, message = P_I) int impact) {}

    public record RiskStatusRequest(@NotNull(message = "Status is required") RiskStatus status) {}

    public record RiskResponse(Long id, String title, String description, String category, int probability, int impact,
                               int riskScore, RiskLevel riskLevel, RiskStatus status, Long ownerId, String ownerName,
                               LocalDate reviewDate, Instant createdAt) {
        public static RiskResponse from(Risk r) {
            return new RiskResponse(r.getId(), r.getTitle(), r.getDescription(), r.getCategory(), r.getProbability(),
                    r.getImpact(), r.getRiskScore(), r.getRiskLevel(), r.getStatus(), r.getOwner().getId(),
                    r.getOwner().getUsername(), r.getReviewDate(), r.getCreatedAt());
        }
    }

    // ---------- tasks ----------
    public record TaskRequest(
            @NotNull(message = "Invalid task details") Long riskId,
            @NotNull(message = "Invalid task details") Long assigneeId,
            @NotBlank(message = "Invalid task details") @Size(max = 150) String title,
            String description,
            @NotNull(message = "Invalid task details") Priority priority,
            @NotNull(message = "Invalid task details")
            @FutureOrPresent(message = "Due date cannot be in the past") LocalDate dueDate) {}

    public record TaskStatusRequest(@NotNull(message = "Status is required") TaskStatus status) {}

    public record TaskResponse(Long id, Long riskId, String riskTitle, Long assigneeId, String assigneeName, String title,
                               String description, Priority priority, TaskStatus status, LocalDate dueDate,
                               Instant completedAt, Instant createdAt) {
        public static TaskResponse from(MitigationTask t) {
            return new TaskResponse(t.getId(), t.getRisk().getId(), t.getRisk().getTitle(), t.getAssignedTo().getId(),
                    t.getAssignedTo().getUsername(), t.getTitle(), t.getDescription(), t.getPriority(), t.getStatus(),
                    t.getDueDate(), t.getCompletedAt(), t.getCreatedAt());
        }
    }

    // ---------- incidents ----------
    public record IncidentRequest(
            @NotBlank(message = "Missing required incident field") @Size(max = 150) String title,
            @NotBlank(message = "Missing required incident field") String description,
            @NotBlank(message = "Missing required incident field") @Size(max = 50) String category,
            @NotNull(message = "Invalid severity") Severity severity,
            Long linkedRiskId) {}

    public record AssignInvestigatorRequest(@NotNull(message = "Investigator is required") Long investigatorId) {}

    public record IncidentStatusRequest(
            @NotNull(message = "Status is required") IncidentStatus status,
            String correctiveAction,
            String resolutionNotes) {}

    public record IncidentResponse(Long id, String title, String description, String category, Severity severity,
                                   IncidentStatus status, Long reportedById, String reportedByName, Long assignedToId,
                                   String assignedToName, Long linkedRiskId, String correctiveAction,
                                   String resolutionNotes, Instant createdAt, Instant resolvedAt, Instant closedAt) {
        public static IncidentResponse from(Incident i) {
            User inv = i.getAssignedTo();
            return new IncidentResponse(i.getId(), i.getTitle(), i.getDescription(), i.getCategory(), i.getSeverity(),
                    i.getStatus(), i.getReportedBy().getId(), i.getReportedBy().getUsername(),
                    inv == null ? null : inv.getId(), inv == null ? null : inv.getUsername(),
                    i.getLinkedRisk() == null ? null : i.getLinkedRisk().getId(),
                    i.getCorrectiveAction(), i.getResolutionNotes(), i.getCreatedAt(), i.getResolvedAt(), i.getClosedAt());
        }
    }

    // ---------- compliance ----------
    public record ComplianceRequest(
            @NotBlank(message = "Missing required control field") @Size(max = 150) String controlName,
            @NotBlank(message = "Missing required control field") String description,
            @NotNull(message = "Missing required control field") Long ownerId,
            @NotNull(message = "Invalid control status") ComplianceStatus status,
            @NotNull(message = "Missing required control field") LocalDate reviewDate) {}

    public record ComplianceResponse(Long id, String controlName, String description, Long ownerId, String ownerName,
                                     ComplianceStatus status, LocalDate reviewDate) {
        public static ComplianceResponse from(ComplianceControl c) {
            return new ComplianceResponse(c.getId(), c.getControlName(), c.getDescription(), c.getOwner().getId(),
                    c.getOwner().getUsername(), c.getStatus(), c.getReviewDate());
        }
    }

    // ---------- audit / dashboard ----------
    public record AuditResponse(Long id, Long userId, String username, String module, String action, String details,
                                Instant timestamp) {
        public static AuditResponse from(AuditLog a) {
            User u = a.getUser();
            return new AuditResponse(a.getId(), u == null ? null : u.getId(), u == null ? null : u.getUsername(),
                    a.getModule(), a.getAction(), a.getDetails(), a.getTimestamp());
        }
    }

    public record DashboardSummary(long totalRisks, long highRisks, long criticalRisks, long openIncidents,
                                   long pendingTasks, long completedTasks, long compliantControls, long totalControls,
                                   List<AuditResponse> recentActivities) {}
}
