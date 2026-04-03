package com.example.todolist.exception;

/**
 * Выбрасывается в ходе пакетного обновления задач, если хотя бы одна задача не найдена.
 * Приводит к откату всей транзакции (@Transactional rollbackFor).
 */
public class TaskBulkOperationException extends RuntimeException {

    private final Long missingTaskId;

    public TaskBulkOperationException(Long missingTaskId) {
        super("Task not found during bulk operation, id=" + missingTaskId + ". Transaction will be rolled back.");
        this.missingTaskId = missingTaskId;
    }

    public Long getMissingTaskId() { return missingTaskId; }
}
