package com.example.todolist.config;

import java.util.UUID;

/** Бин с scope prototype: новый экземпляр при каждом обращении. Генератор ID для задач. */
public class PrototypeScopedBean {

    public Long nextTaskId() {
        // Числовой ID для согласованности с вложениями/избранным.
        return UUID.randomUUID().getMostSignificantBits() & Long.MAX_VALUE;
    }
}
