package com.epam.rd.autocode.assessment.appliances.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class LoggingQuery {

    @Pointcut("@annotation(query)")
    public void executeQuery(LogQuery query) {
    }


    @Before(value = "executeQuery(query)", argNames = "joinPoint,query")
    public void beforeQuery(JoinPoint joinPoint, LogQuery query) {
        log.info("{} with args {}", query.value(), joinPoint.getArgs());
    }

    @AfterReturning(value = "executeQuery(query)", argNames = "joinPoint,query,queryResult", returning = "queryResult")
    public void afterQueryReturning(JoinPoint joinPoint, LogQuery query, Object queryResult) {
        if (queryResult == null) { //void save
            log.info("Query: {} with args:{} was successful",
                    query.value(),
                    joinPoint.getArgs()
            );
        } else {
            log.info("{} with result: {}", query.value(), queryResult);
        }
    }

    @AfterThrowing(value = "executeQuery(query)", argNames = "query,ex", throwing = "ex")
    public void afterQueryThrowing(LogQuery query, Exception ex) {
        log.error("{} with exception", query.value(), ex);
    }

}
