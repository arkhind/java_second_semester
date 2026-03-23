package com.example.todolist.dto;

import com.example.todolist.model.Priority;
import com.example.todolist.validation.DueDateNotBeforeCreation;
import com.example.todolist.validation.OnCreate;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.Set;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "DTO для создания новой задачи")
public record TaskCreateDto(
        @NotBlank(groups = OnCreate.class)
        @Size(min = 3, max = 100, groups = OnCreate.class)
        String title,
        String description,
        @NotNull(groups = OnCreate.class)
        @FutureOrPresent(groups = OnCreate.class)
        @DueDateNotBeforeCreation(groups = OnCreate.class)
        LocalDate dueDate,
        @NotNull(groups = OnCreate.class)
        Priority priority,
        Set<String> tags
) {}

