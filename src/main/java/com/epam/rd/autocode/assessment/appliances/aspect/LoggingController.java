package com.epam.rd.autocode.assessment.appliances.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class LoggingController {

    @Pointcut("within(com.epam.rd.autocode.assessment.appliances.controller.*)")
    public void controllerMethod() {
    }

    @Before(value = "controllerMethod()")
    public void beforeControllerMethod(JoinPoint joinPoint) {
        log.info("Entering {}.{}",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName());
    }

    @AfterReturning(pointcut = "controllerMethod()", returning = "result")
    public void afterReturningControllerMethod(JoinPoint joinPoint, Object result) {
        log.info("Exiting {}.{} with result: {}",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                result);
    }

    @AfterThrowing(pointcut = "controllerMethod()", throwing = "ex")
    public void afterReturningControllerMethod(JoinPoint joinPoint, Exception ex) {
        log.info("Exiting {}.{} with message: {}",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                ex.getMessage());
    }

}
