package com.epam.rd.autocode.assessment.appliances.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Slf4j
@Component
public class LoggingSecurity {

    @Before("@annotation(preAuthorize)")
    public void logSecurityAction(JoinPoint joinPoint, PreAuthorize preAuthorize) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        log.info("SECURITY: User: {} entering: {} with constraint: {}",
                username,
                joinPoint.getSignature().getName(),
                preAuthorize.value());
    }
}
