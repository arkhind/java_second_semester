package com.example.todolist.repository;

import com.example.todolist.model.TaskAttachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Репозиторий вложений на базе Spring Data JPA. */
public interface TaskAttachmentRepository extends JpaRepository<TaskAttachment, Long> {

    /** Все вложения для конкретной задачи. */
    List<TaskAttachment> findByTask_Id(Long taskId);
}
