package com.sjec.erims.domain;

public enum TaskStatus {
    PENDING, IN_PROGRESS, COMPLETED;

    /** Lifecycle: PENDING -> IN_PROGRESS -> COMPLETED. */
    public boolean canMoveTo(TaskStatus next) {
        return (this == PENDING && next == IN_PROGRESS)
            || (this == IN_PROGRESS && next == COMPLETED);
    }
}
