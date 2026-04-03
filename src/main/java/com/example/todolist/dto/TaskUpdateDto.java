package com.example.todolist.dto;

import com.example.todolist.model.Priority;
import com.example.todolist.validation.DueDateNotBeforeCreation;
import com.example.todolist.validation.OnUpdate;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Set;

@Schema(description = "DTO для частичного обновления задачи")
public record TaskUpdateDto(
        @Size(min = 3, max = 100, groups = OnUpdate.class)
        String title,
        @Size(max = 500, groups = OnUpdate.class)
        String description,
        Boolean completed,
        @DueDateNotBeforeCreation(groups = OnUpdate.class)
        LocalDate dueDate,
        Priority priority,
        @Size(max = 5, groups = OnUpdate.class)
        Set<String> tags
) {}

