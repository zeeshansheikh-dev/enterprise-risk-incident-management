package com.sjec.erims.domain;

public enum IncidentStatus {
    OPEN, INVESTIGATING, RESOLVED, CLOSED;

    /** Lifecycle: OPEN -> INVESTIGATING -> RESOLVED -> CLOSED. */
    public boolean canMoveTo(IncidentStatus next) {
        return (this == OPEN && next == INVESTIGATING)
            || (this == INVESTIGATING && next == RESOLVED)
            || (this == RESOLVED && next == CLOSED);
    }
}
