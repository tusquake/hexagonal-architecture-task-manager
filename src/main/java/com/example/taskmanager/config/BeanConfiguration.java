package com.example.taskmanager.config;

import com.example.taskmanager.domain.service.TaskService;
import com.example.taskmanager.port.in.CompleteTaskUseCase;
import com.example.taskmanager.port.in.CreateTaskUseCase;
import com.example.taskmanager.port.in.GetTaskUseCase;
import com.example.taskmanager.port.in.ListTasksUseCase;
import com.example.taskmanager.port.out.TaskRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;

@Configuration
class BeanConfiguration {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    /**
     * The only bean exposing the use-case ports: a transactional decorator wrapping
     * the plain-Java domain service (which is deliberately not a bean itself).
     */
    @Bean
    TransactionalTaskUseCases taskUseCases(TaskRepositoryPort repository, Clock clock,
                                           PlatformTransactionManager txManager) {
        TaskService service = new TaskService(repository, clock);
        TransactionTemplate readOnly = new TransactionTemplate(txManager);
        readOnly.setReadOnly(true);
        return new TransactionalTaskUseCases(service, service, service, service,
                new TransactionTemplate(txManager), readOnly);
    }
}
