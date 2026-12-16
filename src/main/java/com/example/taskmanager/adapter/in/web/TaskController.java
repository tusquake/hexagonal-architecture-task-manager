package com.example.taskmanager.adapter.in.web;

import com.example.taskmanager.port.in.CompleteTaskUseCase;
import com.example.taskmanager.port.in.CompleteTaskUseCase.CompleteTaskCommand;
import com.example.taskmanager.port.in.CreateTaskUseCase;
import com.example.taskmanager.port.in.CreateTaskUseCase.CreateTaskCommand;
import com.example.taskmanager.port.in.GetTaskUseCase;
import com.example.taskmanager.port.in.ListTasksUseCase;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/** Inbound adapter. Depends only on inbound ports, never on the domain service. */
@RestController
@RequestMapping("/api/tasks")
class TaskController {

    private final CreateTaskUseCase createTask;
    private final CompleteTaskUseCase completeTask;
    private final GetTaskUseCase getTask;
    private final ListTasksUseCase listTasks;

    TaskController(CreateTaskUseCase createTask, CompleteTaskUseCase completeTask,
                   GetTaskUseCase getTask, ListTasksUseCase listTasks) {
        this.createTask = createTask;
        this.completeTask = completeTask;
        this.getTask = getTask;
        this.listTasks = listTasks;
    }

    @PostMapping
    ResponseEntity<TaskResponse> create(@Valid @RequestBody CreateTaskRequest request) {
        var task = createTask.create(new CreateTaskCommand(request.title(), request.description()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(task.id()).toUri();
        return ResponseEntity.created(location).body(TaskResponse.from(task));
    }

    @PostMapping("/{id}/complete")
    TaskResponse complete(@PathVariable Long id) {
        return TaskResponse.from(completeTask.complete(new CompleteTaskCommand(id)));
    }

    @GetMapping("/{id}")
    TaskResponse get(@PathVariable Long id) {
        return TaskResponse.from(getTask.get(id));
    }

    @GetMapping
    List<TaskResponse> list() {
        return listTasks.listAll().stream().map(TaskResponse::from).toList();
    }
}
