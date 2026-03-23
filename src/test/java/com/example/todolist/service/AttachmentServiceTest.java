package com.example.todolist.service;

import com.example.todolist.exception.AttachmentNotFoundException;
import com.example.todolist.model.TaskAttachment;
import com.example.todolist.repository.InMemoryTaskAttachmentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.*;

class AttachmentServiceTest {

    @Test
    void store_loadAsResource_and_delete() throws Exception {
        InMemoryTaskAttachmentRepository repo = new InMemoryTaskAttachmentRepository();
        AttachmentService service = new AttachmentService(repo);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "a.txt",
                "text/plain",
                "hello".getBytes()
        );

        TaskAttachment saved = service.storeAttachment(1L, file);
        assertNotNull(saved.getId());
        assertEquals("a.txt", saved.getFileName());
        assertEquals(5, saved.getSize());

        Resource res = service.loadAsResource(saved.getId());
        assertArrayEquals("hello".getBytes(), res.getInputStream().readAllBytes());

        service.deleteAttachment(saved.getId());
        assertTrue(repo.findById(saved.getId()).isEmpty());

        assertThrows(AttachmentNotFoundException.class, () -> service.loadAsResource(saved.getId()));
    }
}

