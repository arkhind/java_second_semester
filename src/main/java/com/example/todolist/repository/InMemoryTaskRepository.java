package com.example.todolist.repository;

import com.example.todolist.model.Task;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory реализация, оставлена для справки.
 * В production-контексте НЕ используется — заменена Spring Data JPA.
 */
public class InMemoryTaskRepository {

    private final Map<Long, Task> storage = new ConcurrentHashMap<>();

    public List<Task> findAll() { return List.copyOf(storage.values()); }

    public Optional<Task> findById(Long id) { return Optional.ofNullable(storage.get(id)); }

    public Task save(Task task) {
        if (task.getId() == null) task.setId(Math.abs(java.util.UUID.randomUUID().getMostSignificantBits()));
        storage.put(task.getId(), task);
        return task;
    }

    public void deleteById(Long id) { storage.remove(id); }
}
