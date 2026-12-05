package com.sjec.erims.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Covers the lifecycle rules in tables 7.3.7 and 7.3.8. */
class StatusTransitionTest {

    @Test
    void taskMustFollowLifecycle() {
        assertTrue(TaskStatus.PENDING.canMoveTo(TaskStatus.IN_PROGRESS));
        assertTrue(TaskStatus.IN_PROGRESS.canMoveTo(TaskStatus.COMPLETED));
        assertFalse(TaskStatus.PENDING.canMoveTo(TaskStatus.COMPLETED));
        assertFalse(TaskStatus.COMPLETED.canMoveTo(TaskStatus.PENDING));
    }

    @Test
    void incidentMustFollowLifecycle() {
        assertTrue(IncidentStatus.OPEN.canMoveTo(IncidentStatus.INVESTIGATING));
        assertTrue(IncidentStatus.INVESTIGATING.canMoveTo(IncidentStatus.RESOLVED));
        assertTrue(IncidentStatus.RESOLVED.canMoveTo(IncidentStatus.CLOSED));
        assertFalse(IncidentStatus.OPEN.canMoveTo(IncidentStatus.CLOSED));
        assertFalse(IncidentStatus.CLOSED.canMoveTo(IncidentStatus.OPEN));
    }
}
