package com.example.todolist.service;

import com.example.todolist.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Сервис статистики задач через Spring Data JPA.
 * Ранее использовал два репозитория (@Qualifier для stub);
 * после миграции на JPA работает с единым TaskRepository.
 */
@Service
public class TaskStatisticsService {

    private final TaskRepository taskRepository;

    public TaskStatisticsService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getRepositoryComparison() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("repositoryType", "Spring Data JPA (PostgreSQL)");
        stats.put("totalTasks", taskRepository.count());
        stats.put("completedTasks", taskRepository.countByCompleted(true));
        stats.put("pendingTasks", taskRepository.countByCompleted(false));
        return stats;
    }
}
