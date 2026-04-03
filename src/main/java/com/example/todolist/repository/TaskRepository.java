package com.example.todolist.repository;

import com.example.todolist.model.Priority;
import com.example.todolist.model.Task;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * Репозиторий задач на базе Spring Data JPA.
 * Включает кастомные методы поиска по полям и аннотированные JPQL-запросы.
 */
public interface TaskRepository extends JpaRepository<Task, Long> {

    /** Поиск задач по статусу выполнения и приоритету. */
    List<Task> findByCompletedAndPriority(boolean completed, Priority priority);

    /** Поиск задач, у которых срок выполнения наступает в указанном диапазоне дат (JPQL). */
    @Query("SELECT t FROM Task t WHERE t.dueDate BETWEEN :from AND :to ORDER BY t.dueDate ASC")
    List<Task> findDueSoon(@Param("from") LocalDate from, @Param("to") LocalDate to);

    /** Подсчёт задач по статусу выполнения. */
    long countByCompleted(boolean completed);

    /**
     * Загрузка всех задач вместе с вложениями за один запрос — решение проблемы N+1.
     * @EntityGraph создаёт LEFT JOIN FETCH для коллекции attachments.
     */
    @EntityGraph(attributePaths = {"attachments"})
    @Query("SELECT DISTINCT t FROM Task t")
    List<Task> findAllWithAttachments();
}
