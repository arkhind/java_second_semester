package com.example.todolist.controller;

import com.example.todolist.model.Task;
import com.example.todolist.service.TaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = TaskController.class)
class TaskControllerTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper objectMapper;
    @MockBean
    TaskService taskService;

    @Test
    void getAllTasks_returnsList() throws Exception {
        Task t = new Task("1", "Title", "Desc", false);
        when(taskService.findAll()).thenReturn(List.of(t));
        mvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("1"))
                .andExpect(jsonPath("$[0].title").value("Title"));
        verify(taskService).findAll();
    }

    @Test
    void getTaskById_found_returns200() throws Exception {
        Task t = new Task("1", "Title", "Desc", false);
        when(taskService.findById("1")).thenReturn(Optional.of(t));
        mvc.perform(get("/api/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.title").value("Title"));
        verify(taskService).findById("1");
    }

    @Test
    void getTaskById_notFound_returns404() throws Exception {
        when(taskService.findById("missing")).thenReturn(Optional.empty());
        mvc.perform(get("/api/tasks/missing"))
                .andExpect(status().isNotFound());
        verify(taskService).findById("missing");
    }

    @Test
    void createTask_returns201AndBody() throws Exception {
        Task input = new Task(null, "New", "Desc", false);
        Task saved = new Task("gen-1", "New", "Desc", false);
        when(taskService.save(any(Task.class))).thenReturn(saved);
        mvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("gen-1"))
                .andExpect(jsonPath("$.title").value("New"));
        verify(taskService).save(any(Task.class));
    }

    @Test
    void updateTask_returns200AndBody() throws Exception {
        Task input = new Task("1", "Updated", "Desc2", true);
        when(taskService.save(any(Task.class))).thenReturn(input);
        mvc.perform(put("/api/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.title").value("Updated"))
                .andExpect(jsonPath("$.completed").value(true));
        verify(taskService).save(any(Task.class));
    }

    @Test
    void deleteTask_found_returns204() throws Exception {
        when(taskService.findById("1")).thenReturn(Optional.of(new Task("1", "x", "y", false)));
        mvc.perform(delete("/api/tasks/1"))
                .andExpect(status().isNoContent());
        verify(taskService).findById("1");
        verify(taskService).deleteById("1");
    }

    @Test
    void deleteTask_notFound_returns404() throws Exception {
        when(taskService.findById("missing")).thenReturn(Optional.empty());
        mvc.perform(delete("/api/tasks/missing"))
                .andExpect(status().isNotFound());
        verify(taskService).findById("missing");
        verify(taskService, never()).deleteById(any());
    }
}
