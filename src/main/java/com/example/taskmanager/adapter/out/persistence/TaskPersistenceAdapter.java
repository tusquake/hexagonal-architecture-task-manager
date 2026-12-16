package com.example.taskmanager.adapter.out.persistence;

import com.example.taskmanager.domain.model.Task;
import com.example.taskmanager.port.out.TaskRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/** Outbound adapter: implements the domain's port using Spring Data JPA. */
@Component
class TaskPersistenceAdapter implements TaskRepositoryPort {

    private final TaskJpaRepository jpaRepository;

    TaskPersistenceAdapter(TaskJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Task save(Task task) {
        return TaskPersistenceMapper.toDomain(jpaRepository.save(TaskPersistenceMapper.toEntity(task)));
    }

    @Override
    public Optional<Task> findById(Long id) {
        return jpaRepository.findById(id).map(TaskPersistenceMapper::toDomain);
    }

    @Override
    public List<Task> findAll() {
        return jpaRepository.findAll().stream().map(TaskPersistenceMapper::toDomain).toList();
    }
}
