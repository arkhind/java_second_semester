package com.example.todolist.controller;

import com.example.todolist.config.RequestScopedBean;
import com.example.todolist.service.TaskStatisticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Простой REST контроллер для проверки работы (GET для проверки DI и статистики). */
@RestController
public class HealthController {

    private final TaskStatisticsService taskStatisticsService;
    private final RequestScopedBean requestScopedBean;

    public HealthController(TaskStatisticsService taskStatisticsService, RequestScopedBean requestScopedBean) {
        this.taskStatisticsService = taskStatisticsService;
        this.requestScopedBean = requestScopedBean;
    }

    @GetMapping("/api/health")
    public Map<String, Object> health() {
        return taskStatisticsService.getRepositoryComparison();
    }

    /** Демонстрация request scope: для каждого запроса свой requestId и startTime. */
    @GetMapping("/api/request-info")
    public Map<String, Object> requestInfo() {
        return Map.of("requestId", requestScopedBean.getRequestId(), "startTimeMillis", requestScopedBean.getStartTimeMillis());
    }
}
