package com.example.todolist.repository;

import com.example.todolist.model.Task;
import java.util.List;
import java.util.Optional;

/** Заглушка репозитория с фиксированными данными (бин создаётся через @Bean в RepositoryConfig). */
public class StubTaskRepository implements TaskRepository {
    private static final List<Task> STUB_TASKS = List.of(
            new Task(){{
                setId(1L);
                setTitle("Stub Task 1");
                setDescription("Description 1");
                setCompleted(false);
            }},
            new Task(){{
                setId(2L);
                setTitle("Stub Task 2");
                setDescription("Description 2");
                setCompleted(true);
            }}
    );

    @Override
    public List<Task> findAll() { return List.copyOf(STUB_TASKS); }

    @Override
    public Optional<Task> findById(Long id) {
        return STUB_TASKS.stream().filter(t -> t.getId().equals(id)).findFirst();
    }

    @Override
    public Task save(Task task) { return task; }

    @Override
    public void deleteById(Long id) {}
}
