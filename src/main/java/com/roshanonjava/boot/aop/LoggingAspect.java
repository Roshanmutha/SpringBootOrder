package com.roshanonjava.boot.aop;

import com.roshanonjava.boot.service.impl.OrderServiceImpl;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);
    // Pointcut
    @Pointcut("execution(* com.roshanonjava.boot.service.*.*(..))")
    public void serviceMethods() {}

    // Before advice
    @Before("serviceMethods()")
    public void logBefore(JoinPoint joinPoint) {
        log.info("#################### Before method: " + joinPoint.getSignature());
    }

    // After advice
    @After("serviceMethods()")
    public void logAfter(JoinPoint joinPoint) {
        log.info("###############     ##### After method: " + joinPoint.getSignature());
    }

    // After returning advice
    @AfterReturning(
            pointcut = "serviceMethods()",
            returning = "result"
    )
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        log.info("#################### Returned value: " + result);
    }

    // After throwing advice
    @AfterThrowing(
            pointcut = "serviceMethods()",
            throwing = "exception"
    )
    public void logAfterThrowing(Exception exception) {
        log.info("#################### Exception: " + exception.getMessage());
    }

    @Around("execution(* com.roshanonjava.boot.service.*.*(..))")
    public Object measureTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();

        Object result = joinPoint.proceed();

        long end = System.currentTimeMillis();
        System.out.println("#################### Method "+
                joinPoint.getSignature() + " executed in " + (end - start) + " ms"
        );

        return result;
    }
}
