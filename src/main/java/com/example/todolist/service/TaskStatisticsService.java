package com.example.todolist.service;

import com.example.todolist.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/** Демонстрирует @Qualifier: инжектирует оба репозитория — основной (@Primary) и stub. */
@Service
public class TaskStatisticsService {
    private final TaskRepository primaryRepository;
    private final TaskRepository stubRepository;

    public TaskStatisticsService(TaskRepository primaryRepository,
                                 @Qualifier("stubTaskRepository") TaskRepository stubRepository) {
        this.primaryRepository = primaryRepository;
        this.stubRepository = stubRepository;
    }

    /** Сравнение: количество задач в primary и stub репозиториях. */
    public Map<String, Object> getRepositoryComparison() {
        Map<String, Object> result = new HashMap<>();
        result.put("primaryRepository", primaryRepository.getClass().getSimpleName());
        result.put("primaryCount", primaryRepository.findAll().size());
        result.put("stubRepository", stubRepository.getClass().getSimpleName());
        result.put("stubCount", stubRepository.findAll().size());
        return result;
    }
}
