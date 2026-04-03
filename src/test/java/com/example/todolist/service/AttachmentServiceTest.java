package com.example.todolist.service;

import com.example.todolist.exception.AttachmentNotFoundException;
import com.example.todolist.exception.TaskNotFoundException;
import com.example.todolist.model.Task;
import com.example.todolist.model.TaskAttachment;
import com.example.todolist.repository.TaskAttachmentRepository;
import com.example.todolist.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttachmentServiceTest {

    @Mock
    private TaskAttachmentRepository attachmentRepository;
    @Mock
    private TaskRepository taskRepository;

    private AttachmentService service;

    @BeforeEach
    void setUp() {
        service = new AttachmentService(attachmentRepository, taskRepository);
    }

    @Test
    void storeAttachment_taskExists_savesMetadata() throws Exception {
        Task task = new Task();
        task.setId(1L);
        task.setTitle("Test");
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        TaskAttachment stub = new TaskAttachment();
        stub.setId(42L);
        stub.setTask(task);
        stub.setFileName("a.txt");
        stub.setSize(5);
        when(attachmentRepository.save(any())).thenReturn(stub);

        MockMultipartFile file = new MockMultipartFile(
                "file", "a.txt", "text/plain", "hello".getBytes());

        TaskAttachment saved = service.storeAttachment(1L, file);

        assertNotNull(saved.getId());
        assertEquals("a.txt", saved.getFileName());
        assertEquals(5, saved.getSize());
        verify(taskRepository).findById(1L);
        verify(attachmentRepository).save(any());
    }

    @Test
    void storeAttachment_taskNotFound_throwsException() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        MockMultipartFile file = new MockMultipartFile(
                "file", "b.txt", "text/plain", "data".getBytes());

        assertThrows(TaskNotFoundException.class,
                () -> service.storeAttachment(99L, file));
    }

    @Test
    void getAttachment_notFound_throwsAttachmentNotFoundException() {
        when(attachmentRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(AttachmentNotFoundException.class,
                () -> service.getAttachment(10L));
    }

    @Test
    void getAllByTaskId_delegatesToRepository() {
        when(attachmentRepository.findByTask_Id(1L)).thenReturn(java.util.List.of());

        service.getAllByTaskId(1L);

        verify(attachmentRepository).findByTask_Id(1L);
    }
}
