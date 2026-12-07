package com.akshat.JobApp.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

import static java.lang.Character.getName;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoggingAspect.class);

    @Pointcut("execution(* com.akshat.JobApp.service.JobService.*(..))")
    public void jobServiceMethods(){
    }

   @Before("jobServiceMethods()")
   public void logBefore(JoinPoint jp){
        LOGGER.info("[BEFORE] {} called with args {}", jp.getSignature().getName(),Arrays.toString(jp.getArgs()));
   }

   @After("jobServiceMethods()")
   public void logAfter(JoinPoint jp){
        LOGGER.info("[AFTER] {} finished", jp.getSignature().getName());
   }

   @AfterReturning(pointcut ="jobServiceMethods()", returning = "result")
   public void logAfterReturning(JoinPoint jp, Object result){
        LOGGER.info("[AFTER RETURNING] {} returned {}", jp.getSignature().getName(),result);
   }

   @AfterThrowing(pointcut = "jobServiceMethods()" , throwing = "ex")
    public void logAfterThrowing(JoinPoint jp, Exception ex){
        LOGGER.info("[AFTER THROWING] {} failed {}", jp.getSignature().getName(),ex.getMessage() );
   }

}
