package com.example.todolist.exception;

public class AttachmentNotFoundException extends RuntimeException {
    private final Long attachmentId;

    public AttachmentNotFoundException(Long attachmentId) {
        super("Attachment not found: " + attachmentId);
        this.attachmentId = attachmentId;
    }

    public Long getAttachmentId() {
        return attachmentId;
    }
}

