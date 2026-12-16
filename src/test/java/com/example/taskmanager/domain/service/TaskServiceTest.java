package com.example.taskmanager.domain.service;

import com.example.taskmanager.domain.model.Task;
import com.example.taskmanager.domain.model.TaskNotFoundException;
import com.example.taskmanager.domain.model.TaskStatus;
import com.example.taskmanager.port.in.CompleteTaskUseCase.CompleteTaskCommand;
import com.example.taskmanager.port.in.CreateTaskUseCase.CreateTaskCommand;
import com.example.taskmanager.port.out.TaskRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** No Spring context: proves the core runs detached from the framework. */
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");

    @Mock TaskRepositoryPort repository;
    TaskService service;

    @BeforeEach
    void setUp() {
        service = new TaskService(repository, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void createPersistsAnOpenTask() {
        when(repository.save(any(Task.class))).thenAnswer(i -> {
            Task t = i.getArgument(0);
            return new Task(1L, t.title(), t.description(), t.status(), t.createdAt(), t.completedAt());
        });

        Task created = service.create(new CreateTaskCommand("Write docs", "readme"));

        assertEquals(1L, created.id());
        assertEquals(TaskStatus.OPEN, created.status());
        assertEquals(NOW, created.createdAt());
        verify(repository).save(any(Task.class));
    }

    @Test
    void createRejectsBlankTitle() {
        assertThrows(IllegalArgumentException.class,
                () -> service.create(new CreateTaskCommand(" ", null)));
        verifyNoInteractions(repository);
    }

    @Test
    void completeMarksTaskCompleted() {
        Task open = new Task(1L, "t", null, TaskStatus.OPEN, NOW.minusSeconds(60), null);
        when(repository.findById(1L)).thenReturn(Optional.of(open));
        when(repository.save(any(Task.class))).thenAnswer(i -> i.getArgument(0));

        Task done = service.complete(new CompleteTaskCommand(1L));

        assertEquals(TaskStatus.COMPLETED, done.status());
        assertEquals(NOW, done.completedAt());
    }

    @Test
    void completeUnknownTaskThrowsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> service.complete(new CompleteTaskCommand(99L)));
        verify(repository, never()).save(any());
    }

    @Test
    void completingTwiceIsRejected() {
        Task done = new Task(1L, "t", null, TaskStatus.COMPLETED, NOW, NOW);
        when(repository.findById(1L)).thenReturn(Optional.of(done));

        assertThrows(IllegalStateException.class, () -> service.complete(new CompleteTaskCommand(1L)));
        verify(repository, never()).save(any());
    }
}
