package com.example.taskmanager.port.in;

import com.example.taskmanager.domain.model.Task;

public interface CompleteTaskUseCase {

    Task complete(CompleteTaskCommand command);

    record CompleteTaskCommand(Long taskId) {}
}
