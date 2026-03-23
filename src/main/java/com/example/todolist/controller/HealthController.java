package com.example.todolist.controller;

import com.example.todolist.config.RequestScopedBean;
import com.example.todolist.service.TaskStatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;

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
    @Operation(summary = "Health check")
    @ApiResponse(responseCode = "200", description = "OK")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(taskStatisticsService.getRepositoryComparison());
    }

    /** Демонстрация request scope: для каждого запроса свой requestId и startTime. */
    @GetMapping("/api/request-info")
    @Operation(summary = "Request info")
    @ApiResponse(responseCode = "200", description = "OK")
    public ResponseEntity<Map<String, Object>> requestInfo() {
        return ResponseEntity.ok(Map.of("requestId", requestScopedBean.getRequestId(), "startTimeMillis", requestScopedBean.getStartTimeMillis()));
    }
}
