package com.example.todolist.controller;

import com.example.todolist.dto.AttachmentResponseDto;
import com.example.todolist.model.TaskAttachment;
import com.example.todolist.service.AttachmentService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AttachmentController {
    private final AttachmentService attachmentService;

    public AttachmentController(AttachmentService attachmentService) {
        this.attachmentService = attachmentService;
    }

    @PostMapping(value = "/tasks/{taskId}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload task attachment")
    @ApiResponse(responseCode = "201", description = "Attachment created")
    @ApiResponse(responseCode = "404", description = "Task not found")
    public ResponseEntity<AttachmentResponseDto> store(@PathVariable Long taskId,
                                                         @RequestParam("file") MultipartFile file) throws Exception {
        TaskAttachment saved = attachmentService.storeAttachment(taskId, file);
        return ResponseEntity.status(201).body(toDto(saved));
    }

    @GetMapping("/tasks/{taskId}/attachments")
    @Operation(summary = "List task attachments")
    @ApiResponse(responseCode = "200", description = "Attachments list returned")
    public ResponseEntity<List<AttachmentResponseDto>> listByTask(@PathVariable Long taskId) {
        return ResponseEntity.ok(
                attachmentService.getAllByTaskId(taskId).stream().map(this::toDto).toList()
        );
    }

    @GetMapping("/attachments/{attachmentId}")
    @Operation(summary = "Download attachment")
    @ApiResponse(responseCode = "200", description = "File download")
    @ApiResponse(responseCode = "404", description = "Attachment not found")
    public ResponseEntity<Resource> download(@PathVariable Long attachmentId) {
        TaskAttachment attachment = attachmentService.getAttachment(attachmentId);
        Resource resource = attachmentService.loadAsResource(attachmentId);

        MediaType contentType = attachment.getContentType() == null
                ? MediaType.APPLICATION_OCTET_STREAM
                : MediaType.parseMediaType(attachment.getContentType());

        return ResponseEntity.ok()
                .contentType(contentType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + attachment.getFileName() + "\"")
                .contentLength(attachment.getSize())
                .body(resource);
    }

    @DeleteMapping("/attachments/{attachmentId}")
    @Operation(summary = "Delete attachment")
    @ApiResponse(responseCode = "204", description = "Attachment deleted")
    @ApiResponse(responseCode = "404", description = "Attachment not found")
    public ResponseEntity<Void> delete(@PathVariable Long attachmentId) throws Exception {
        attachmentService.deleteAttachment(attachmentId);
        return ResponseEntity.noContent().build();
    }

    private AttachmentResponseDto toDto(TaskAttachment a) {
        return new AttachmentResponseDto(a.getId(), a.getFileName(), a.getSize(), a.getUploadedAt());
    }
}

