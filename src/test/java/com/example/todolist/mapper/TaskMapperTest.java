package com.example.todolist.mapper;

import com.example.todolist.dto.TaskCreateDto;
import com.example.todolist.dto.TaskResponseDto;
import com.example.todolist.dto.TaskUpdateDto;
import com.example.todolist.model.Priority;
import com.example.todolist.model.Task;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TaskMapperTest {

    private final TaskMapper mapper = Mappers.getMapper(TaskMapper.class);

    @Test
    void toEntity_mapsCreateDto() {
        TaskCreateDto dto = new TaskCreateDto(
                "T",
                "D",
                LocalDate.now().plusDays(1),
                Priority.LOW,
                Set.of("tag")
        );

        Task task = mapper.toEntity(dto);
        assertNull(task.getId());
        assertEquals("T", task.getTitle());
        assertEquals("D", task.getDescription());
        assertEquals(dto.dueDate(), task.getDueDate());
        assertEquals(dto.priority(), task.getPriority());
        assertEquals(dto.tags(), task.getTags());
    }

    @Test
    void updateEntity_ignoresNulls() {
        Task task = new Task();
        task.setId(1L);
        task.setCreatedAt(LocalDateTime.now().minusDays(2));
        task.setTitle("Old");
        task.setDescription("Old desc");
        task.setCompleted(false);
        task.setDueDate(LocalDate.now().plusDays(10));
        task.setPriority(Priority.MEDIUM);
        task.setTags(Set.of("a"));

        TaskUpdateDto dto = new TaskUpdateDto(
                "New",
                null,
                true,
                null,
                null,
                null
        );

        mapper.updateEntity(dto, task);

        assertEquals(1L, task.getId());
        assertEquals("New", task.getTitle());
        assertEquals("Old desc", task.getDescription());
        assertTrue(task.isCompleted());
        assertEquals(Priority.MEDIUM, task.getPriority());
        assertEquals(Set.of("a"), task.getTags());
    }

    @Test
    void toResponseDto_mapsAllFields() {
        Task task = new Task();
        task.setId(2L);
        task.setCreatedAt(LocalDateTime.now().minusDays(1));
        task.setTitle("T");
        task.setDescription("D");
        task.setCompleted(true);
        task.setDueDate(LocalDate.now());
        task.setPriority(Priority.HIGH);
        task.setTags(Set.of("x"));

        TaskResponseDto dto = mapper.toResponseDto(task);
        assertEquals(2L, dto.id());
        assertTrue(dto.completed());
        assertEquals("T", dto.title());
        assertEquals(Priority.HIGH, dto.priority());
    }
}

