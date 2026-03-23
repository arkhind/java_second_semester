package com.example.todolist.controller;

import com.example.todolist.dto.AttachmentResponseDto;
import com.example.todolist.exception.AttachmentNotFoundException;
import com.example.todolist.model.TaskAttachment;
import com.example.todolist.service.AttachmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.mock.web.MockMultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AttachmentController.class)
class AttachmentControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    AttachmentService attachmentService;

    @Test
    void store_returns201() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "a.txt",
                "text/plain",
                "hello".getBytes()
        );

        TaskAttachment saved = new TaskAttachment();
        saved.setId(10L);
        saved.setTaskId(1L);
        saved.setFileName("a.txt");
        saved.setStoredFileName("uuid.txt");
        saved.setContentType("text/plain");
        saved.setSize(5);
        saved.setUploadedAt(LocalDateTime.now());

        when(attachmentService.storeAttachment(eq(1L), any())).thenReturn(saved);

        mvc.perform(multipart("/api/tasks/1/attachments").file(file))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.fileName").value("a.txt"))
                .andExpect(jsonPath("$.size").value(5));
    }

    @Test
    void listByTask_returns200() throws Exception {
        TaskAttachment a1 = new TaskAttachment();
        a1.setId(1L);
        a1.setTaskId(1L);
        a1.setFileName("a.txt");
        a1.setSize(3);
        a1.setUploadedAt(LocalDateTime.now());

        TaskAttachment a2 = new TaskAttachment();
        a2.setId(2L);
        a2.setTaskId(1L);
        a2.setFileName("b.txt");
        a2.setSize(4);
        a2.setUploadedAt(LocalDateTime.now());

        when(attachmentService.getAllByTaskId(1L)).thenReturn(List.of(a1, a2));

        mvc.perform(get("/api/tasks/1/attachments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    void download_returnsResourceAndHeaders() throws Exception {
        TaskAttachment a = new TaskAttachment();
        a.setId(7L);
        a.setFileName("a.txt");
        a.setStoredFileName("uuid.txt");
        a.setContentType("text/plain");
        a.setSize(5);
        a.setUploadedAt(LocalDateTime.now());

        Resource resource = new ByteArrayResource("hello".getBytes());

        when(attachmentService.getAttachment(7L)).thenReturn(a);
        when(attachmentService.loadAsResource(7L)).thenReturn(resource);

        mvc.perform(get("/api/attachments/7"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"a.txt\""));
    }

    @Test
    void delete_returns204() throws Exception {
        doNothing().when(attachmentService).deleteAttachment(7L);
        mvc.perform(delete("/api/attachments/7"))
                .andExpect(status().isNoContent());
        verify(attachmentService).deleteAttachment(7L);
    }

    @Test
    void download_notFound_returns404() throws Exception {
        when(attachmentService.getAttachment(99L)).thenThrow(new AttachmentNotFoundException(99L));
        mvc.perform(get("/api/attachments/99"))
                .andExpect(status().isNotFound());
    }
}

