package com.example.taskmanager.adapter.out.persistence;

import com.example.taskmanager.domain.model.Task;

final class TaskPersistenceMapper {

    private TaskPersistenceMapper() {}

    static TaskJpaEntity toEntity(Task t) {
        return new TaskJpaEntity(t.id(), t.title(), t.description(), t.status(),
                t.createdAt(), t.completedAt());
    }

    static Task toDomain(TaskJpaEntity e) {
        return new Task(e.getId(), e.getTitle(), e.getDescription(), e.getStatus(),
                e.getCreatedAt(), e.getCompletedAt());
    }
}
