package com.example.todolist.validation;

import com.example.todolist.model.Task;
import com.example.todolist.service.TaskService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.HandlerMapping;

import java.time.LocalDate;
import java.util.Map;

@Component
public class DueDateNotBeforeCreationValidator implements ConstraintValidator<DueDateNotBeforeCreation, LocalDate> {

    private final TaskService taskService;

    public DueDateNotBeforeCreationValidator(TaskService taskService) {
        this.taskService = taskService;
    }

    @Override
    public boolean isValid(LocalDate dueDate, ConstraintValidatorContext context) {
        if (dueDate == null) return true;

        Long taskId = extractTaskId();
        LocalDate creationDate = LocalDate.now();

        if (taskId != null) {
            Task task = taskService.findById(taskId).orElse(null);
            if (task != null && task.getCreatedAt() != null) creationDate = task.getCreatedAt().toLocalDate();
        }

        return !dueDate.isBefore(creationDate);
    }

    private Long extractTaskId() {
        var attrs = RequestContextHolder.getRequestAttributes();
        if (!(attrs instanceof ServletRequestAttributes servletAttrs)) return null;

        HttpServletRequest request = servletAttrs.getRequest();
        Object vars = request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        if (!(vars instanceof Map<?, ?> map)) return null;

        Object raw = map.get("id");
        if (raw == null) raw = map.get("taskId");
        if (raw == null) return null;

        return Long.valueOf(raw.toString());
    }
}

