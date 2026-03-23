package com.example.todolist.config;

import com.example.todolist.repository.TaskRepository;
import com.example.todolist.service.TaskService;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

/** BeanPostProcessor: логирует создание и инициализацию бинов TaskService и TaskRepository. */
@Component
public class TaskLifecycleProcessor implements BeanPostProcessor {
    private static final Logger log = Logger.getLogger(TaskLifecycleProcessor.class.getName());

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof TaskService || bean instanceof TaskRepository) {
            log.info("[Lifecycle] Before init: " + beanName + " (" + bean.getClass().getSimpleName() + ")");
        }
        return bean;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof TaskService || bean instanceof TaskRepository) {
            log.info("[Lifecycle] After init: " + beanName + " (" + bean.getClass().getSimpleName() + ")");
        }
        return bean;
    }
}
