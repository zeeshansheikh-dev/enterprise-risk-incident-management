package com.sjec.erims.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.Instant;

@Entity @Table(name = "audit_logs")
@Getter @Setter @NoArgsConstructor
public class AuditLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user; // null for events with no authenticated actor (e.g. failed login)

    @Column(nullable = false, length = 50)
    private String module; // AUTH, USER, RISK, TASK, INCIDENT, COMPLIANCE

    @Column(nullable = false, length = 50)
    private String action;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String details; // never put passwords / tokens here

    @CreationTimestamp @Column(nullable = false, updatable = false)
    private Instant timestamp;
}
