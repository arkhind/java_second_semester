package com.example.todolist.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.web.context.annotation.RequestScope;

/** Конфигурация бинов с разными scope: request и prototype. */
@Configuration
public class ScopeBeansConfig {

    @Bean
    @RequestScope
    public RequestScopedBean requestScopedBean() {
        return new RequestScopedBean();
    }

    @Bean
    @Scope("prototype")
    public PrototypeScopedBean prototypeScopedBean() {
        return new PrototypeScopedBean();
    }
}
