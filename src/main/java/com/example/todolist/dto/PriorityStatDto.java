package com.example.todolist.dto;

/** DTO для статистики задач по приоритетам (используется в JdbcTemplate RowMapper). */
public record PriorityStatDto(String priority, long taskCount) {}
