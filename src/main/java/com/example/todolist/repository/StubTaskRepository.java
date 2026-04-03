package com.example.todolist.repository;

import com.example.todolist.model.Task;

import java.util.List;
import java.util.Optional;

/**
 * Заглушка с фиксированными данными.
 * Использовалась в HW2 для демонстрации @Qualifier.
 * В основном контексте приложения больше не присутствует.
 */
public class StubTaskRepository {

    private static final List<Task> STUB_TASKS;

    static {
        Task t1 = new Task();
        t1.setId(1L);
        t1.setTitle("Stub Task 1");
        t1.setDescription("Description 1");
        t1.setCompleted(false);

        Task t2 = new Task();
        t2.setId(2L);
        t2.setTitle("Stub Task 2");
        t2.setDescription("Description 2");
        t2.setCompleted(true);

        STUB_TASKS = List.of(t1, t2);
    }

    public List<Task> findAll() { return List.copyOf(STUB_TASKS); }

    public Optional<Task> findById(Long id) {
        return STUB_TASKS.stream().filter(t -> t.getId().equals(id)).findFirst();
    }

    public Task save(Task task) { return task; }

    public void deleteById(Long id) {}
}
