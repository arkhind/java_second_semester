package com.example.todolist.config;

import org.springframework.context.annotation.Configuration;

/**
 * Конфигурация слоя репозиториев.
 * Ранее здесь регистрировался StubTaskRepository (@Bean);
 * после перехода на Spring Data JPA бины репозиториев создаются автоматически.
 */
@Configuration
public class RepositoryConfig {
    // Spring Data JPA автоматически создаёт реализации TaskRepository и TaskAttachmentRepository.
}
