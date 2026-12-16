package com.example.taskmanager.port.in;

import com.example.taskmanager.domain.model.Task;

import java.util.List;

public interface ListTasksUseCase {
    List<Task> listAll();
}
