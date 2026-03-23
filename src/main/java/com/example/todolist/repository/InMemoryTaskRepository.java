package com.example.todolist.repository;

import com.example.todolist.model.Task;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** In-memory реализация репозитория задач (основной, @Primary). */
@Component
@Primary
public class InMemoryTaskRepository implements TaskRepository {
    private final Map<Long, Task> storage = new ConcurrentHashMap<>();

    @Override
    public List<Task> findAll() { return List.copyOf(storage.values()); }

    @Override
    public Optional<Task> findById(Long id) { return Optional.ofNullable(storage.get(id)); }

    @Override
    public Task save(Task task) {
        if (task.getId() == null) task.setId(Math.abs(java.util.UUID.randomUUID().getMostSignificantBits()));
        storage.put(task.getId(), task);
        return task;
    }

    @Override
    public void deleteById(Long id) { storage.remove(id); }
}
