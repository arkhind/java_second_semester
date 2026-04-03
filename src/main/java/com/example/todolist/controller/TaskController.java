package com.example.todolist.controller;

import com.example.todolist.dto.TaskCreateDto;
import com.example.todolist.dto.TaskResponseDto;
import com.example.todolist.dto.TaskUpdateDto;
import com.example.todolist.exception.TaskNotFoundException;
import com.example.todolist.mapper.TaskMapper;
import com.example.todolist.model.Task;
import com.example.todolist.service.TaskService;
import com.example.todolist.validation.OnCreate;
import com.example.todolist.validation.OnUpdate;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST контроллер для CRUD операций с задачами.
 * Добавлены эндпоинты: пакетное завершение и задачи с вложениями.
 */
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;
    private final TaskMapper taskMapper;

    public TaskController(TaskService taskService, TaskMapper taskMapper) {
        this.taskService = taskService;
        this.taskMapper = taskMapper;
    }

    @GetMapping
    @Operation(summary = "Get all tasks")
    @ApiResponse(responseCode = "200", description = "Tasks list returned")
    public ResponseEntity<List<TaskResponseDto>> getAllTasks() {
        var tasks = taskService.findAll();
        return ResponseEntity.ok()
                .header("X-Total-Count", String.valueOf(tasks.size()))
                .body(tasks.stream().map(taskMapper::toResponseDto).toList());
    }

    @GetMapping("/with-attachments")
    @Operation(summary = "Get all tasks with their attachments (N+1 safe)")
    @ApiResponse(responseCode = "200", description = "Tasks with attachments returned")
    public ResponseEntity<List<TaskResponseDto>> getAllTasksWithAttachments() {
        var tasks = taskService.findAllWithAttachments();
        return ResponseEntity.ok(tasks.stream().map(taskMapper::toResponseDto).toList());
    }

    @GetMapping("/due-soon")
    @Operation(summary = "Get tasks due within next 7 days")
    @ApiResponse(responseCode = "200", description = "Upcoming tasks returned")
    public ResponseEntity<List<TaskResponseDto>> getDueSoon() {
        var tasks = taskService.findDueSoon();
        return ResponseEntity.ok(tasks.stream().map(taskMapper::toResponseDto).toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get task by id")
    @ApiResponse(responseCode = "200", description = "Task returned")
    @ApiResponse(responseCode = "404", description = "Task not found")
    public ResponseEntity<TaskResponseDto> getTaskById(@PathVariable Long id) {
        Task task = taskService.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
        return ResponseEntity.ok(taskMapper.toResponseDto(task));
    }

    @PostMapping
    @Operation(summary = "Create task")
    @ApiResponse(responseCode = "201", description = "Task created")
    public ResponseEntity<TaskResponseDto> createTask(
            @RequestBody @Validated(OnCreate.class) TaskCreateDto dto) {
        Task saved = taskService.save(taskMapper.toEntity(dto));
        return ResponseEntity.status(HttpStatus.CREATED).body(taskMapper.toResponseDto(saved));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update task")
    @ApiResponse(responseCode = "200", description = "Task updated")
    @ApiResponse(responseCode = "404", description = "Task not found")
    public ResponseEntity<TaskResponseDto> updateTask(
            @PathVariable Long id,
            @RequestBody @Validated(OnUpdate.class) TaskUpdateDto dto) {
        Task task = taskService.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
        taskMapper.updateEntity(dto, task);
        Task updated = taskService.save(task);
        return ResponseEntity.ok(taskMapper.toResponseDto(updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete task")
    @ApiResponse(responseCode = "204", description = "Task deleted")
    @ApiResponse(responseCode = "404", description = "Task not found")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Пакетное завершение задач. Если хоть одна задача не существует —
     * возвращается 422, все изменения откатываются.
     */
    @PostMapping("/bulk-complete")
    @Operation(summary = "Mark multiple tasks as completed (transactional)")
    @ApiResponse(responseCode = "204", description = "All tasks completed")
    @ApiResponse(responseCode = "422", description = "One of the tasks not found, transaction rolled back")
    public ResponseEntity<Void> bulkComplete(@RequestBody List<Long> ids) {
        taskService.bulkCompleteTasks(ids);
        return ResponseEntity.noContent().build();
    }
}
