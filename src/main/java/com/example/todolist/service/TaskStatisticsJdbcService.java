package com.example.todolist.service;

import com.example.todolist.dto.PriorityStatDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Сервис статистики задач с использованием JdbcTemplate.
 * Демонстрирует прямые SQL-запросы и RowMapper для маппинга результатов.
 */
@Service
public class TaskStatisticsJdbcService {

    private final JdbcTemplate jdbcTemplate;

    public TaskStatisticsJdbcService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Возвращает количество задач по каждому приоритету.
     * Использует GROUP BY и RowMapper для маппинга ResultSet → PriorityStatDto.
     */
    @Transactional(readOnly = true)
    public List<PriorityStatDto> getTasksCountByPriority() {
        String sql = "SELECT priority, COUNT(*) AS task_count FROM tasks GROUP BY priority ORDER BY priority";
        return jdbcTemplate.query(sql, new PriorityRowMapper());
    }

    /**
     * Возвращает статистику в виде Map приоритет → количество (удобно для REST-ответа).
     */
    @Transactional(readOnly = true)
    public Map<String, Long> getTasksCountByPriorityAsMap() {
        return getTasksCountByPriority().stream()
                .collect(Collectors.toMap(
                        dto -> dto.priority() != null ? dto.priority() : "NONE",
                        PriorityStatDto::taskCount
                ));
    }

    /** RowMapper для маппинга строки результата в {@link PriorityStatDto}. */
    private static class PriorityRowMapper implements RowMapper<PriorityStatDto> {
        @Override
        public PriorityStatDto mapRow(ResultSet rs, int rowNum) throws SQLException {
            String priority = rs.getString("priority");
            long count = rs.getLong("task_count");
            return new PriorityStatDto(priority, count);
        }
    }
}
