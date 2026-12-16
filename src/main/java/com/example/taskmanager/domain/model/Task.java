package com.example.taskmanager.domain.model;

import java.time.Instant;
import java.util.Objects;

/** Domain aggregate. Immutable; state changes return a new instance. No framework annotations. */
public final class Task {

    private final Long id;
    private final String title;
    private final String description;
    private final TaskStatus status;
    private final Instant createdAt;
    private final Instant completedAt;

    public Task(Long id, String title, String description, TaskStatus status,
                Instant createdAt, Instant completedAt) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Task title must not be blank");
        }
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = Objects.requireNonNull(status, "status");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.completedAt = completedAt;
    }

    public static Task open(String title, String description, Instant now) {
        return new Task(null, title, description, TaskStatus.OPEN, now, null);
    }

    public Task complete(Instant now) {
        if (status == TaskStatus.COMPLETED) {
            throw new IllegalStateException("Task " + id + " is already completed");
        }
        return new Task(id, title, description, TaskStatus.COMPLETED, createdAt, now);
    }

    public Long id() { return id; }
    public String title() { return title; }
    public String description() { return description; }
    public TaskStatus status() { return status; }
    public Instant createdAt() { return createdAt; }
    public Instant completedAt() { return completedAt; }
}
