package com.example.todolist.config;

import java.util.UUID;

/** Бин с scope request: новый экземпляр на каждый HTTP-запрос. */
public class RequestScopedBean {
    private final String requestId = UUID.randomUUID().toString();
    private final long startTimeMillis = System.currentTimeMillis();

    public String getRequestId() { return requestId; }
    public long getStartTimeMillis() { return startTimeMillis; }
}
