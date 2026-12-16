package com.example.taskmanager.port.in;

import com.example.taskmanager.domain.model.Task;

public interface GetTaskUseCase {
    Task get(Long id);
}
