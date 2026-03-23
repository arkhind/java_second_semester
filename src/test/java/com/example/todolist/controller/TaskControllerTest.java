package com.example.todolist.controller;

import com.example.todolist.dto.TaskCreateDto;
import com.example.todolist.dto.TaskUpdateDto;
import com.example.todolist.mapper.TaskMapperImpl;
import com.example.todolist.model.Task;
import com.example.todolist.model.Priority;
import com.example.todolist.service.TaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = TaskController.class)
@Import(TaskMapperImpl.class)
class TaskControllerTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper objectMapper;
    @MockBean
    TaskService taskService;

    @Test
    void getAllTasks_returnsList() throws Exception {
        Task t = new Task();
        t.setId(1L);
        t.setTitle("Title");
        t.setDescription("Desc");
        t.setCompleted(false);
        t.setCreatedAt(LocalDateTime.now());
        t.setDueDate(LocalDate.now());
        t.setPriority(Priority.LOW);
        t.setTags(Set.of("a"));
        when(taskService.findAll()).thenReturn(List.of(t));
        mvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Title"));
        verify(taskService).findAll();
    }

    @Test
    void getTaskById_found_returns200() throws Exception {
        Task t = new Task();
        t.setId(1L);
        t.setTitle("Title");
        t.setDescription("Desc");
        t.setCompleted(false);
        t.setCreatedAt(LocalDateTime.now());
        t.setDueDate(LocalDate.now());
        t.setPriority(Priority.LOW);
        t.setTags(Set.of("a"));
        when(taskService.findById(1L)).thenReturn(Optional.of(t));
        mvc.perform(get("/api/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Title"));
        verify(taskService).findById(1L);
    }

    @Test
    void getTaskById_notFound_returns404() throws Exception {
        when(taskService.findById(99L)).thenReturn(Optional.empty());
        mvc.perform(get("/api/tasks/99"))
                .andExpect(status().isNotFound());
        verify(taskService).findById(99L);
    }

    @Test
    void createTask_returns201AndBody() throws Exception {
        TaskCreateDto input = new TaskCreateDto(
                "New",
                "Desc",
                LocalDate.now().plusDays(1),
                Priority.MEDIUM,
                Set.of("x")
        );

        Task saved = new Task();
        saved.setId(5L);
        saved.setTitle("New");
        saved.setDescription("Desc");
        saved.setCompleted(false);
        saved.setCreatedAt(LocalDateTime.now());
        saved.setDueDate(input.dueDate());
        saved.setPriority(input.priority());
        saved.setTags(input.tags());

        when(taskService.save(any(Task.class))).thenReturn(saved);
        mvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.title").value("New"));
        verify(taskService).save(any(Task.class));
    }

    @Test
    void updateTask_returns200AndBody() throws Exception {
        Task existing = new Task();
        existing.setId(1L);
        existing.setTitle("Old");
        existing.setDescription("Desc");
        existing.setCompleted(false);
        existing.setCreatedAt(LocalDateTime.now());
        existing.setDueDate(LocalDate.now().plusDays(1));
        existing.setPriority(Priority.LOW);
        existing.setTags(Set.of("a"));

        when(taskService.findById(1L)).thenReturn(Optional.of(existing));
        when(taskService.save(any(Task.class))).thenReturn(existing);

        TaskUpdateDto input = new TaskUpdateDto(
                "Updated",
                null,
                true,
                null,
                null,
                null
        );
        mvc.perform(put("/api/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Updated"))
                .andExpect(jsonPath("$.completed").value(true));
        verify(taskService).findById(1L);
        verify(taskService).save(any(Task.class));
    }

    @Test
    void deleteTask_found_returns204() throws Exception {
        Task existing = new Task();
        existing.setId(1L);
        existing.setTitle("x");
        existing.setDescription("y");
        existing.setCompleted(false);
        existing.setCreatedAt(LocalDateTime.now());
        existing.setDueDate(LocalDate.now());

        when(taskService.findById(1L)).thenReturn(Optional.of(existing));
        mvc.perform(delete("/api/tasks/1"))
                .andExpect(status().isNoContent());
        verify(taskService).findById(1L);
        verify(taskService).deleteById(1L);
    }

    @Test
    void deleteTask_notFound_returns404() throws Exception {
        when(taskService.findById(99L)).thenReturn(Optional.empty());
        mvc.perform(delete("/api/tasks/99"))
                .andExpect(status().isNotFound());
        verify(taskService).findById(99L);
        verify(taskService, never()).deleteById(any());
    }

    @Test
    void createTask_dueDateInPast_returns400() throws Exception {
        TaskCreateDto input = new TaskCreateDto(
                "New",
                "Desc",
                LocalDate.now().minusDays(1),
                Priority.MEDIUM,
                Set.of("x")
        );

        mvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    void updateTask_dueDateBeforeCreation_returns400() throws Exception {
        Task existing = new Task();
        existing.setId(1L);
        existing.setTitle("Old");
        existing.setDescription("Old");
        existing.setCompleted(false);
        existing.setCreatedAt(LocalDateTime.now().minusDays(5));
        existing.setDueDate(LocalDate.now());
        existing.setPriority(Priority.LOW);
        existing.setTags(Set.of("a"));

        when(taskService.findById(1L)).thenReturn(Optional.of(existing));

        TaskUpdateDto input = new TaskUpdateDto(
                null,
                null,
                null,
                LocalDate.now().minusDays(10),
                null,
                null
        );

        mvc.perform(put("/api/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));

        verify(taskService, never()).save(any(Task.class));
    }
}
