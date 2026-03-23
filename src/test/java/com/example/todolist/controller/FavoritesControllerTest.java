package com.example.todolist.controller;

import com.example.todolist.exception.TaskNotFoundException;
import com.example.todolist.mapper.TaskMapperImpl;
import com.example.todolist.model.Priority;
import com.example.todolist.model.Task;
import com.example.todolist.service.FavoritesService;
import com.example.todolist.service.TaskService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = FavoritesController.class)
@Import({FavoritesService.class, TaskMapperImpl.class})
class FavoritesControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    TaskService taskService;

    @Test
    void add_favorite_setsSessionAttr_andReturns200() throws Exception {
        Task t = new Task();
        t.setId(1L);
        t.setTitle("T");
        t.setDescription("D");
        t.setCompleted(false);
        t.setCreatedAt(LocalDateTime.now());
        t.setDueDate(LocalDate.now());
        t.setPriority(Priority.LOW);

        MockHttpSession session = new MockHttpSession();
        when(taskService.findById(1L)).thenReturn(Optional.of(t));

        mvc.perform(post("/api/favorites/1").session(session))
                .andExpect(status().isOk());

        Object raw = session.getAttribute("favoriteTaskIds");
        Assertions.assertNotNull(raw);
        Assertions.assertTrue(((Set<?>) raw).contains(1L));
    }

    @Test
    void add_favorite_whenTaskMissing_returns404() throws Exception {
        MockHttpSession session = new MockHttpSession();
        when(taskService.findById(1L)).thenReturn(Optional.empty());

        mvc.perform(post("/api/favorites/1").session(session))
                .andExpect(status().isNotFound());
    }

    @Test
    void get_favorites_returnsList() throws Exception {
        Task t1 = new Task();
        t1.setId(1L);
        t1.setTitle("One");
        t1.setDescription("D1");
        t1.setCompleted(false);
        t1.setCreatedAt(LocalDateTime.now());
        t1.setDueDate(LocalDate.now());
        t1.setPriority(Priority.LOW);

        Task t2 = new Task();
        t2.setId(2L);
        t2.setTitle("Two");
        t2.setDescription("D2");
        t2.setCompleted(true);
        t2.setCreatedAt(LocalDateTime.now());
        t2.setDueDate(LocalDate.now());
        t2.setPriority(Priority.HIGH);

        when(taskService.findById(1L)).thenReturn(Optional.of(t1));
        when(taskService.findById(2L)).thenReturn(Optional.of(t2));

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("favoriteTaskIds", new LinkedHashSet<>(List.of(1L, 2L)));

        mvc.perform(get("/api/favorites").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    void remove_favorite_returns204_andUpdatesSession() throws Exception {
        Task t = new Task();
        t.setId(1L);
        t.setTitle("T");
        t.setDescription("D");
        t.setCompleted(false);
        t.setCreatedAt(LocalDateTime.now());
        t.setDueDate(LocalDate.now());
        t.setPriority(Priority.LOW);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("favoriteTaskIds", new LinkedHashSet<>(List.of(1L)));
        when(taskService.findById(1L)).thenReturn(Optional.of(t));

        mvc.perform(delete("/api/favorites/1").session(session))
                .andExpect(status().isNoContent());

        Object raw = session.getAttribute("favoriteTaskIds");
        Assertions.assertNotNull(raw);
        Assertions.assertFalse(((Set<?>) raw).contains(1L));
    }
}

