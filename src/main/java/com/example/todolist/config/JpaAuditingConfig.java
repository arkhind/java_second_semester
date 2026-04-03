package com.example.todolist.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Конфигурация JPA Auditing (@CreatedDate, @LastModifiedDate).
 * Вынесено в отдельный класс, чтобы не конфликтовало с @WebMvcTest.
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}
