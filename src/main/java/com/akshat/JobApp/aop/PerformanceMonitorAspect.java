package com.akshat.JobApp.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class PerformanceMonitorAspect {

    private static final Logger LOGGER = LoggerFactory.getLogger(PerformanceMonitorAspect.class);

    @Around("execution(* com.akshat.JobApp.service.JobService.*(..))")
    public Object monitorTime(ProceedingJoinPoint jp) throws Throwable{
        long start = System.currentTimeMillis();
        try {
            return jp.proceed();
        } finally {
            long timeTaken = System.currentTimeMillis() - start;
            LOGGER.info("[PERFORMANCE] {} took {} ms",jp.getSignature().getName(), timeTaken);
        }
    }
}
