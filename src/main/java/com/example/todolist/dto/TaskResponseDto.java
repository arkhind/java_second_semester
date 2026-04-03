package com.example.todolist.dto;

import com.example.todolist.model.Priority;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Schema(description = "DTO ответа: задача")
public record TaskResponseDto(
        Long id,
        LocalDateTime createdAt,
        String title,
        String description,
        boolean completed,
        LocalDate dueDate,
        Priority priority,
        Set<String> tags
) {}

