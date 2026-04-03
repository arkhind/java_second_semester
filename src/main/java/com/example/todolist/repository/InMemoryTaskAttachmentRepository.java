package com.example.todolist.repository;

import com.example.todolist.model.TaskAttachment;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory реализация, оставлена для справки.
 * В production-контексте НЕ используется — заменена Spring Data JPA.
 */
public class InMemoryTaskAttachmentRepository {

    private final ConcurrentHashMap<Long, TaskAttachment> storage = new ConcurrentHashMap<>();
    private final AtomicLong idSeq = new AtomicLong(1);

    public TaskAttachment save(TaskAttachment attachment) {
        if (attachment.getId() == null) attachment.setId(idSeq.getAndIncrement());
        storage.put(attachment.getId(), attachment);
        return attachment;
    }

    public Optional<TaskAttachment> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public List<TaskAttachment> findByTask_Id(Long taskId) {
        return storage.values().stream()
                .filter(a -> a.getTaskId() != null && a.getTaskId().equals(taskId))
                .toList();
    }

    public void deleteById(Long id) { storage.remove(id); }
}
