package com.example.todolist.service;

import com.example.todolist.exception.AttachmentNotFoundException;
import com.example.todolist.model.TaskAttachment;
import com.example.todolist.repository.TaskAttachmentRepository;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AttachmentService {
    private final TaskAttachmentRepository repository;
    private final Path uploadDir = Path.of("uploads");

    public AttachmentService(TaskAttachmentRepository repository) {
        this.repository = repository;
    }

    public TaskAttachment storeAttachment(Long taskId, MultipartFile file) throws Exception {
        Files.createDirectories(uploadDir);

        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) ext = original.substring(original.lastIndexOf('.'));

        String storedFileName = UUID.randomUUID() + ext;
        Path target = uploadDir.resolve(storedFileName);

        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }

        TaskAttachment attachment = new TaskAttachment();
        attachment.setTaskId(taskId);
        attachment.setFileName(original);
        attachment.setStoredFileName(storedFileName);
        attachment.setContentType(file.getContentType());
        attachment.setSize(file.getSize());
        attachment.setUploadedAt(LocalDateTime.now());

        return repository.save(attachment);
    }

    public TaskAttachment getAttachment(Long attachmentId) {
        return repository.findById(attachmentId).orElseThrow(() -> new AttachmentNotFoundException(attachmentId));
    }

    public Resource loadAsResource(Long attachmentId) {
        TaskAttachment attachment = getAttachment(attachmentId);
        Path path = uploadDir.resolve(attachment.getStoredFileName());
        if (!Files.exists(path)) throw new AttachmentNotFoundException(attachmentId);
        return new FileSystemResource(path);
    }

    public void deleteAttachment(Long attachmentId) throws Exception {
        TaskAttachment attachment = getAttachment(attachmentId);
        Path path = uploadDir.resolve(attachment.getStoredFileName());
        Files.deleteIfExists(path);
        repository.deleteById(attachmentId);
    }

    public java.util.List<TaskAttachment> getAllByTaskId(Long taskId) {
        return repository.findAllByTaskId(taskId);
    }
}

