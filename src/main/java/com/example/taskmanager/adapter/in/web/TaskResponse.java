package com.example.taskmanager.adapter.in.web;

import com.example.taskmanager.domain.model.Task;

import java.time.Instant;

public record TaskResponse(Long id, String title, String description, String status,
                           Instant createdAt, Instant completedAt) {

    static TaskResponse from(Task t) {
        return new TaskResponse(t.id(), t.title(), t.description(), t.status().name(),
                t.createdAt(), t.completedAt());
    }
}
