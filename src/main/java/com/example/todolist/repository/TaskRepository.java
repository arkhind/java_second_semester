package com.example.todolist.repository;

import com.example.todolist.model.Task;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для CRUD операций с задачами.
 * Реализации: InMemoryTaskRepository (@Primary), StubTaskRepository (заглушка).
 */
public interface TaskRepository {
    List<Task> findAll();
    Optional<Task> findById(String id);
    Task save(Task task);
    void deleteById(String id);
}
