package com.example.todolist.service;

import com.example.todolist.exception.TaskBulkOperationException;
import com.example.todolist.model.Priority;
import com.example.todolist.model.Task;
import com.example.todolist.repository.TaskRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Интеграционные тесты TaskService с реальной БД (H2 in-memory, профиль test).
 * WebEnvironment.NONE — контекст без веб-слоя, чтобы не грузить Swagger
 * (springdoc 2.8.x требует Spring 6.2, у нас 6.1).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
class TaskServiceIntegrationTest {

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskRepository taskRepository;

    @AfterEach
    void tearDown() {
        taskRepository.deleteAll();
    }

    // ─── bulkCompleteTasks: успешный сценарий ───────────────────────────────

    @Test
    void bulkCompleteTasks_allExist_marksAllCompleted() {
        Task t1 = saveTask("Task Alpha", Priority.HIGH);
        Task t2 = saveTask("Task Beta", Priority.LOW);

        taskService.bulkCompleteTasks(List.of(t1.getId(), t2.getId()));

        assertThat(taskRepository.findById(t1.getId()).orElseThrow().isCompleted()).isTrue();
        assertThat(taskRepository.findById(t2.getId()).orElseThrow().isCompleted()).isTrue();
    }

    // ─── bulkCompleteTasks: откат транзакции ────────────────────────────────

    @Test
    void bulkCompleteTasks_missingId_rollsBackEntireTransaction() {
        Task t1 = saveTask("Rollback Task 1", Priority.MEDIUM);
        Task t2 = saveTask("Rollback Task 2", Priority.MEDIUM);
        Long nonExistentId = 999_999L;

        // Передаём t1, несуществующий ID, t2 — должен сработать откат
        assertThatThrownBy(
                () -> taskService.bulkCompleteTasks(List.of(t1.getId(), nonExistentId, t2.getId()))
        ).isInstanceOf(TaskBulkOperationException.class)
                .hasMessageContaining(String.valueOf(nonExistentId));

        // После отката ни одна задача не должна стать выполненной
        assertThat(taskRepository.findById(t1.getId()).orElseThrow().isCompleted()).isFalse();
        assertThat(taskRepository.findById(t2.getId()).orElseThrow().isCompleted()).isFalse();
    }

    @Test
    void bulkCompleteTasks_emptyList_doesNothing() {
        assertThatCode(() -> taskService.bulkCompleteTasks(List.of()))
                .doesNotThrowAnyException();
    }

    // ─── findDueSoon ─────────────────────────────────────────────────────────

    @Test
    void findDueSoon_returnsOnlyUpcomingTasks() {
        Task dueSoon = saveTask("Due in 2 days", Priority.HIGH);
        dueSoon.setDueDate(java.time.LocalDate.now().plusDays(2));
        taskRepository.save(dueSoon);

        Task dueLater = saveTask("Due in 30 days", Priority.LOW);
        dueLater.setDueDate(java.time.LocalDate.now().plusDays(30));
        taskRepository.save(dueLater);

        List<Task> result = taskService.findDueSoon();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Due in 2 days");
    }

    // ─── findAllWithAttachments ──────────────────────────────────────────────

    @Test
    void findAllWithAttachments_doesNotThrowLazyInitializationException() {
        saveTask("Task without attachment", Priority.LOW);

        List<Task> tasks = taskService.findAllWithAttachments();

        assertThat(tasks).isNotEmpty();
        // Доступ к attachments вне транзакции не должен бросать LazyInitializationException
        tasks.forEach(t -> assertThat(t.getAttachments()).isNotNull());
    }

    // ─── save / delete ───────────────────────────────────────────────────────

    @Test
    void save_newTask_assignsIdAndAuditFields() {
        Task task = new Task();
        task.setTitle("New task");
        task.setPriority(Priority.MEDIUM);

        Task saved = taskService.save(task);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void deleteById_existingTask_removesFromDb() {
        Task task = saveTask("To be deleted", Priority.LOW);

        taskService.deleteById(task.getId());

        assertThat(taskRepository.findById(task.getId())).isEmpty();
    }

    // ─── helpers ────────────────────────────────────────────────────────────

    private Task saveTask(String title, Priority priority) {
        Task task = new Task();
        task.setTitle(title);
        task.setPriority(priority);
        return taskRepository.save(task);
    }
}
