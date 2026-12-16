package com.example.taskmanager.domain.service;

import com.example.taskmanager.domain.model.Task;
import com.example.taskmanager.domain.model.TaskNotFoundException;
import com.example.taskmanager.port.in.CompleteTaskUseCase;
import com.example.taskmanager.port.in.CreateTaskUseCase;
import com.example.taskmanager.port.in.GetTaskUseCase;
import com.example.taskmanager.port.in.ListTasksUseCase;
import com.example.taskmanager.port.out.TaskRepositoryPort;

import java.time.Clock;
import java.util.List;

/** Pure business logic. Plain Java: no Spring, Jakarta or JPA. */
public class TaskService
        implements CreateTaskUseCase, CompleteTaskUseCase, GetTaskUseCase, ListTasksUseCase {

    private final TaskRepositoryPort repository;
    private final Clock clock;

    public TaskService(TaskRepositoryPort repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    public Task create(CreateTaskCommand command) {
        return repository.save(Task.open(command.title(), command.description(), clock.instant()));
    }

    @Override
    public Task complete(CompleteTaskCommand command) {
        Task task = repository.findById(command.taskId())
                .orElseThrow(() -> new TaskNotFoundException(command.taskId()));
        return repository.save(task.complete(clock.instant()));
    }

    @Override
    public Task get(Long id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    @Override
    public List<Task> listAll() {
        return repository.findAll();
    }
}
