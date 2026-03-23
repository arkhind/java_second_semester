package com.example.todolist.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Метаданные вложения")
public record AttachmentResponseDto(
        Long id,
        String fileName,
        long size,
        LocalDateTime uploadedAt
) {}

