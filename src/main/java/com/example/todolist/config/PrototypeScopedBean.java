package com.example.todolist.config;

import java.util.UUID;

/** Бин с scope prototype: новый экземпляр при каждом обращении. Генератор ID для задач. */
public class PrototypeScopedBean {

    public String nextTaskId() {
        return "task-" + UUID.randomUUID().toString();
    }
}
