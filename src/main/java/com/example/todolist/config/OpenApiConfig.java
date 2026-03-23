package com.example.todolist.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("To-Do List API")
                .version("2.0.0")
                .description("To-Do List Manager MVP with DTOs, validation, attachments, favorites and preferences")
                .contact(new Contact().name("API Support").email("support@example.com")));
    }
}

