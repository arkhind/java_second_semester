package com.example.todolist.service;

import com.example.todolist.config.PrototypeScopedBean;
import com.example.todolist.model.Task;
import com.example.todolist.repository.TaskRepository;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

/**
 * Сервис управления задачами. Инжектирует TaskRepository через конструктор.
 * Инициализирует кэш при старте (@PostConstruct), сохраняет статистику при остановке (@PreDestroy).
 * Для новых задач использует PrototypeScopedBean для генерации ID.
 */
@Service
public class TaskService {
    private static final Logger log = Logger.getLogger(TaskService.class.getName());
    private final TaskRepository taskRepository;
    private final PrototypeScopedBean prototypeScopedBean;
    private final Map<String, Task> taskCache = new ConcurrentHashMap<>();

    @Value("${app.name:To-Do List Manager}")
    private String appName;
    @Value("${app.version:1.0}")
    private String appVersion;

    public TaskService(TaskRepository taskRepository, PrototypeScopedBean prototypeScopedBean) {
        this.taskRepository = taskRepository;
        this.prototypeScopedBean = prototypeScopedBean;
    }

    @PostConstruct
    public void initCache() {
        List<Task> tasks = taskRepository.findAll();
        tasks.stream().limit(10).forEach(t -> taskCache.put(t.getId(), t));
        log.info("TaskService cache initialized with " + taskCache.size() + " tasks (app: " + appName + " v" + appVersion + ")");
    }

    @PreDestroy
    public void cleanup() {
        int count = taskCache.size();
        log.info("TaskService destroying. Cached tasks count: " + count);
        Path stats = Path.of("task-stats.txt");
        try {
            Files.writeString(stats, "Cached tasks at shutdown: " + count + "\nApp: " + appName + " " + appVersion);
        } catch (IOException e) {
            log.warning("Could not write stats: " + e.getMessage());
        }
    }

    public List<Task> findAll() {
        List<Task> all = taskRepository.findAll();
        all.forEach(t -> taskCache.put(t.getId(), t));
        return all;
    }

    public Optional<Task> findById(String id) {
        Task cached = taskCache.get(id);
        if (cached != null) return Optional.of(cached);
        return taskRepository.findById(id).map(t -> {
            taskCache.put(t.getId(), t);
            return t;
        });
    }

    public Task save(Task task) {
        if (task.getId() == null) task.setId(prototypeScopedBean.nextTaskId());
        Task saved = taskRepository.save(task);
        taskCache.put(saved.getId(), saved);
        return saved;
    }

    public void deleteById(String id) {
        taskRepository.deleteById(id);
        taskCache.remove(id);
    }
}
