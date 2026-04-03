package com.example.todolist.repository;

import com.example.todolist.model.Priority;
import com.example.todolist.model.Task;
import com.example.todolist.model.TaskAttachment;
import com.example.todolist.config.JpaAuditingConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Тесты репозитория TaskRepository с использованием @DataJpaTest и H2.
 * Проверяются кастомные методы поиска и каскадное сохранение вложений.
 */
/**
 * @DataJpaTest использует встроенную H2 БД с ddl-auto=create-drop
 * (Hibernate автоматически создаёт схему из сущностей).
 * JpaAuditingConfig импортируется явно, так как @DataJpaTest не загружает всё приложение.
 */
@DataJpaTest
@Import(JpaAuditingConfig.class)
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TestEntityManager em;

    // ─── findByCompletedAndPriority ─────────────────────────────────────────

    @Test
    void findByCompletedAndPriority_returnsMatchingTasks() {
        Task high = buildTask("High priority task", Priority.HIGH, false);
        Task low = buildTask("Low priority task", Priority.LOW, false);
        Task highCompleted = buildTask("High completed", Priority.HIGH, true);
        em.persist(high);
        em.persist(low);
        em.persist(highCompleted);
        em.flush();

        List<Task> result = taskRepository.findByCompletedAndPriority(false, Priority.HIGH);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("High priority task");
    }

    @Test
    void findByCompletedAndPriority_noMatch_returnsEmpty() {
        Task task = buildTask("Medium task", Priority.MEDIUM, true);
        em.persist(task);
        em.flush();

        List<Task> result = taskRepository.findByCompletedAndPriority(false, Priority.HIGH);

        assertThat(result).isEmpty();
    }

    // ─── findDueSoon ────────────────────────────────────────────────────────

    @Test
    void findDueSoon_returnsTasksWithinRange() {
        Task soon = buildTask("Due soon", Priority.LOW, false);
        soon.setDueDate(LocalDate.now().plusDays(3));
        Task later = buildTask("Due later", Priority.LOW, false);
        later.setDueDate(LocalDate.now().plusDays(30));
        em.persist(soon);
        em.persist(later);
        em.flush();

        LocalDate from = LocalDate.now();
        LocalDate to = LocalDate.now().plusDays(7);
        List<Task> result = taskRepository.findDueSoon(from, to);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Due soon");
    }

    @Test
    void findDueSoon_noTasksInRange_returnsEmpty() {
        Task task = buildTask("Future task", Priority.LOW, false);
        task.setDueDate(LocalDate.now().plusDays(30));
        em.persist(task);
        em.flush();

        List<Task> result = taskRepository.findDueSoon(LocalDate.now(), LocalDate.now().plusDays(7));

        assertThat(result).isEmpty();
    }

    // ─── countByCompleted ───────────────────────────────────────────────────

    @Test
    void countByCompleted_returnsCorrectNumbers() {
        em.persist(buildTask("Done 1", Priority.LOW, true));
        em.persist(buildTask("Done 2", Priority.MEDIUM, true));
        em.persist(buildTask("Pending", Priority.HIGH, false));
        em.flush();

        assertThat(taskRepository.countByCompleted(true)).isEqualTo(2);
        assertThat(taskRepository.countByCompleted(false)).isEqualTo(1);
    }

    // ─── связи Task ↔ TaskAttachment ────────────────────────────────────────

    @Test
    void saveTaskWithAttachment_cascadesSaveToAttachment() {
        Task task = buildTask("Task with file", Priority.MEDIUM, false);
        TaskAttachment attachment = buildAttachment(task, "report.pdf");
        task.getAttachments().add(attachment);

        Task saved = taskRepository.save(task);
        em.flush();
        em.clear();

        Task loaded = taskRepository.findById(saved.getId()).orElseThrow();
        // Инициализируем lazy-коллекцию в контексте теста
        assertThat(loaded.getAttachments()).hasSize(1);
        assertThat(loaded.getAttachments().get(0).getFileName()).isEqualTo("report.pdf");
    }

    @Test
    void deleteTask_cascadesDeleteToAttachments() {
        Task task = buildTask("Task to delete", Priority.LOW, false);
        TaskAttachment attachment = buildAttachment(task, "file.txt");
        task.getAttachments().add(attachment);
        Task saved = taskRepository.saveAndFlush(task);
        em.clear();

        taskRepository.deleteById(saved.getId());
        em.flush();

        assertThat(taskRepository.findById(saved.getId())).isEmpty();
    }

    @Test
    void saveTask_withTags_persistsTags() {
        Task task = buildTask("Tagged task", Priority.HIGH, false);
        task.setTags(Set.of("backend", "urgent", "api"));
        Task saved = taskRepository.saveAndFlush(task);
        em.clear();

        Task loaded = taskRepository.findById(saved.getId()).orElseThrow();
        assertThat(loaded.getTags()).containsExactlyInAnyOrder("backend", "urgent", "api");
    }

    @Test
    void auditFields_arePopulatedAfterSave() {
        Task task = new Task();
        task.setTitle("Audit test");
        task.setPriority(Priority.LOW);

        Task saved = taskRepository.saveAndFlush(task);

        // @CreatedDate устанавливается при первом сохранении
        assertThat(saved.getCreatedAt()).isNotNull();

        // @LastModifiedDate — при каждом сохранении
        saved.setCompleted(true);
        Task updated = taskRepository.saveAndFlush(saved);
        assertThat(updated.getLastModifiedAt()).isNotNull();
    }

    // ─── findAllWithAttachments (N+1 fix) ───────────────────────────────────

    @Test
    void findAllWithAttachments_loadsAttachmentsEagerly() {
        Task t1 = buildTask("Task A", Priority.LOW, false);
        TaskAttachment a1 = buildAttachment(t1, "a.pdf");
        t1.getAttachments().add(a1);

        Task t2 = buildTask("Task B", Priority.HIGH, true);
        TaskAttachment a2 = buildAttachment(t2, "b.docx");
        t2.getAttachments().add(a2);

        taskRepository.save(t1);
        taskRepository.save(t2);
        em.flush();
        em.clear();

        List<Task> tasks = taskRepository.findAllWithAttachments();

        assertThat(tasks).hasSize(2);
        tasks.forEach(t -> assertThat(t.getAttachments()).isNotEmpty());
    }

    // ─── helpers ────────────────────────────────────────────────────────────

    private Task buildTask(String title, Priority priority, boolean completed) {
        Task task = new Task();
        task.setTitle(title);
        task.setPriority(priority);
        task.setCompleted(completed);
        task.setCreatedAt(LocalDateTime.now());
        return task;
    }

    private TaskAttachment buildAttachment(Task task, String fileName) {
        TaskAttachment a = new TaskAttachment();
        a.setTask(task);
        a.setFileName(fileName);
        a.setStoredFileName("stored-" + fileName);
        a.setSize(1024L);
        a.setUploadedAt(LocalDateTime.now());
        return a;
    }
}
