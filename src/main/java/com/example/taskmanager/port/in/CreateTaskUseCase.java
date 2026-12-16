package com.example.taskmanager.port.in;

import com.example.taskmanager.domain.model.Task;

public interface CreateTaskUseCase {

    Task create(CreateTaskCommand command);

    record CreateTaskCommand(String title, String description) {}
}
