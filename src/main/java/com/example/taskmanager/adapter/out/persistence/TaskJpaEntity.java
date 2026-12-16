package com.example.taskmanager.adapter.out.persistence;

import com.example.taskmanager.domain.model.TaskStatus;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "tasks")
class TaskJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status;

    @Column(nullable = false)
    private Instant createdAt;

    private Instant completedAt;

    protected TaskJpaEntity() {} // JPA

    TaskJpaEntity(Long id, String title, String description, TaskStatus status,
                  Instant createdAt, Instant completedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.createdAt = createdAt;
        this.completedAt = completedAt;
    }

    Long getId() { return id; }
    String getTitle() { return title; }
    String getDescription() { return description; }
    TaskStatus getStatus() { return status; }
    Instant getCreatedAt() { return createdAt; }
    Instant getCompletedAt() { return completedAt; }
}
