package com.example.todolist.controller;

import com.example.todolist.dto.TaskResponseDto;
import com.example.todolist.exception.TaskNotFoundException;
import com.example.todolist.mapper.TaskMapper;
import com.example.todolist.service.FavoritesService;
import com.example.todolist.service.TaskService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
public class FavoritesController {
    private final FavoritesService favoritesService;
    private final TaskService taskService;
    private final TaskMapper taskMapper;

    public FavoritesController(FavoritesService favoritesService, TaskService taskService, TaskMapper taskMapper) {
        this.favoritesService = favoritesService;
        this.taskService = taskService;
        this.taskMapper = taskMapper;
    }

    @PostMapping("/{taskId}")
    @Operation(summary = "Add task to favorites")
    @ApiResponse(responseCode = "200", description = "Added to favorites")
    @ApiResponse(responseCode = "404", description = "Task not found")
    public ResponseEntity<Void> add(@PathVariable Long taskId, HttpSession session) {
        if (taskService.findById(taskId).isEmpty()) throw new TaskNotFoundException(taskId);
        favoritesService.addFavorite(taskId, session);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{taskId}")
    @Operation(summary = "Remove task from favorites")
    @ApiResponse(responseCode = "204", description = "Removed from favorites")
    @ApiResponse(responseCode = "404", description = "Task not found")
    public ResponseEntity<Void> remove(@PathVariable Long taskId, HttpSession session) {
        if (taskService.findById(taskId).isEmpty()) throw new TaskNotFoundException(taskId);
        favoritesService.removeFavorite(taskId, session);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(summary = "Get favorite tasks")
    @ApiResponse(responseCode = "200", description = "Favorites returned")
    public ResponseEntity<List<TaskResponseDto>> list(HttpSession session) {
        var ids = favoritesService.getFavoriteTaskIdList(session);
        List<TaskResponseDto> result = ids.stream()
                .map(id -> taskService.findById(id).orElse(null))
                .filter(task -> task != null)
                .map(taskMapper::toResponseDto)
                .toList();
        return ResponseEntity.ok(result);
    }
}

