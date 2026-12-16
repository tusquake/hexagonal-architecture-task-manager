package com.example.taskmanager.config;

import com.example.taskmanager.domain.model.Task;
import com.example.taskmanager.port.in.CompleteTaskUseCase;
import com.example.taskmanager.port.in.CreateTaskUseCase;
import com.example.taskmanager.port.in.GetTaskUseCase;
import com.example.taskmanager.port.in.ListTasksUseCase;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;

/**
 * Transactional decorator around the pure domain service. Each use case runs in one
 * transaction, so the domain stays free of @Transactional.
 */
class TransactionalTaskUseCases
        implements CreateTaskUseCase, CompleteTaskUseCase, GetTaskUseCase, ListTasksUseCase {

    private final CreateTaskUseCase create;
    private final CompleteTaskUseCase complete;
    private final GetTaskUseCase get;
    private final ListTasksUseCase list;
    private final TransactionTemplate tx;
    private final TransactionTemplate readOnlyTx;

    TransactionalTaskUseCases(CreateTaskUseCase create, CompleteTaskUseCase complete,
                              GetTaskUseCase get, ListTasksUseCase list,
                              TransactionTemplate tx, TransactionTemplate readOnlyTx) {
        this.create = create;
        this.complete = complete;
        this.get = get;
        this.list = list;
        this.tx = tx;
        this.readOnlyTx = readOnlyTx;
    }

    @Override public Task create(CreateTaskCommand c) { return tx.execute(s -> create.create(c)); }
    @Override public Task complete(CompleteTaskCommand c) { return tx.execute(s -> complete.complete(c)); }
    @Override public Task get(Long id) { return readOnlyTx.execute(s -> get.get(id)); }
    @Override public List<Task> listAll() { return readOnlyTx.execute(s -> list.listAll()); }
}
