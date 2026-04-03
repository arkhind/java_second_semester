package com.example.todolist.service;

import com.example.todolist.config.PrototypeScopedBean;
import com.example.todolist.exception.TaskBulkOperationException;
import com.example.todolist.exception.TaskNotFoundException;
import com.example.todolist.model.Priority;
import com.example.todolist.model.Task;
import com.example.todolist.repository.TaskRepository;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Сервис управления задачами.
 * Инжектирует TaskRepository (Spring Data JPA) через конструктор.
 * Поддерживает транзакционные операции, в том числе пакетное обновление с откатом.
 */
@Service
public class TaskService {

    private static final Logger log = Logger.getLogger(TaskService.class.getName());

    private final TaskRepository taskRepository;
    private final PrototypeScopedBean prototypeScopedBean;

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
        long count = taskRepository.count();
        log.info("TaskService initialized. Tasks in DB: " + count + " | app: " + appName + " v" + appVersion);
    }

    @PreDestroy
    public void cleanup() {
        long count = taskRepository.count();
        log.info("TaskService shutting down. Total tasks: " + count);
        Path stats = Path.of("task-stats.txt");
        try {
            Files.writeString(stats, "Tasks at shutdown: " + count + "\nApp: " + appName + " " + appVersion);
        } catch (IOException e) {
            log.warning("Could not write stats file: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public List<Task> findAll() {
        return taskRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Task> findById(Long id) {
        return taskRepository.findById(id);
    }

    @Transactional
    public Task save(Task task) {
        // ID и createdAt проставляются автоматически: @GeneratedValue и @CreatedDate
        return taskRepository.save(task);
    }

    @Transactional
    public void deleteById(Long id) {
        if (!taskRepository.existsById(id)) throw new TaskNotFoundException(id);
        taskRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Task> findByCompletedAndPriority(boolean completed, Priority priority) {
        return taskRepository.findByCompletedAndPriority(completed, priority);
    }

    /** Задачи со сроком выполнения в ближайшие 7 дней. */
    @Transactional(readOnly = true)
    public List<Task> findDueSoon() {
        LocalDate today = LocalDate.now();
        return taskRepository.findDueSoon(today, today.plusDays(7));
    }

    /**
     * Загружает все задачи вместе с вложениями за один SQL-запрос.
     * Решение проблемы N+1: используется @EntityGraph в репозитории.
     */
    @Transactional(readOnly = true)
    public List<Task> findAllWithAttachments() {
        return taskRepository.findAllWithAttachments();
    }

    /**
     * Пакетное завершение задач. Если хотя бы одна задача не найдена —
     * бросается {@link TaskBulkOperationException} и вся транзакция откатывается.
     *
     * <p>Параметры @Transactional выбраны явно:
     * <ul>
     *   <li>{@code propagation = REQUIRED} — подключается к существующей транзакции или создаёт новую</li>
     *   <li>{@code isolation = READ_COMMITTED} — читаем только закоммиченные данные других транзакций</li>
     *   <li>{@code rollbackFor = TaskBulkOperationException.class} — явный откат при кастомном исключении</li>
     * </ul>
     */
    @Transactional(
            propagation = Propagation.REQUIRED,
            isolation = Isolation.READ_COMMITTED,
            rollbackFor = TaskBulkOperationException.class
    )
    public void bulkCompleteTasks(List<Long> ids) {
        for (Long id : ids) {
            Task task = taskRepository.findById(id)
                    .orElseThrow(() -> new TaskBulkOperationException(id));
            task.setCompleted(true);
            // dirty checking Hibernate автоматически сохранит изменение при коммите
        }
    }
}
