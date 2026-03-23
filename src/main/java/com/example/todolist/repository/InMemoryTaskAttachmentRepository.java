package com.example.todolist.repository;

import com.example.todolist.model.TaskAttachment;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class InMemoryTaskAttachmentRepository implements TaskAttachmentRepository {
    private final ConcurrentHashMap<Long, TaskAttachment> storage = new ConcurrentHashMap<>();
    private final AtomicLong idSeq = new AtomicLong(1);

    @Override
    public TaskAttachment save(TaskAttachment attachment) {
        if (attachment.getId() == null) attachment.setId(idSeq.getAndIncrement());
        storage.put(attachment.getId(), attachment);
        return attachment;
    }

    @Override
    public Optional<TaskAttachment> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<TaskAttachment> findAllByTaskId(Long taskId) {
        return storage.values().stream()
                .filter(a -> a.getTaskId() != null && a.getTaskId().equals(taskId))
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        storage.remove(id);
    }
}

