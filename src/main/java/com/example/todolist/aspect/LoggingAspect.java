package com.example.todolist.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.logging.Logger;

/** Аспект: логирует вызовы публичных методов в пакете сервисов (аргументы и результат). */
@Aspect
@Component
public class LoggingAspect {
    private static final Logger log = Logger.getLogger(LoggingAspect.class.getName());

    @Around("execution(public * com.example.todolist.service..*(..))")
    public Object logServiceCalls(ProceedingJoinPoint pjp) throws Throwable {
        String method = pjp.getSignature().toShortString();
        Object[] args = pjp.getArgs();
        log.info("[AOP] Enter " + method + " args=" + Arrays.toString(args));
        Object result = pjp.proceed();
        log.info("[AOP] Exit " + method + " result=" + result);
        return result;
    }
}
