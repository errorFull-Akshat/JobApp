package com.akshat.JobApp.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ValidationAspect {

   private static final Logger LOGGER = LoggerFactory.getLogger(ValidationAspect.class);

   @Around("execution(* com.akshat.JobApp.service.JobService.getJob(..)) && args(postId)")
    public Object validateAndFixPostId(ProceedingJoinPoint jp, int postId) throws Throwable{
       if(postId < 0){
           LOGGER.warn("[VALIDATION] postId {} is negative, converting to {} ", postId, -postId);
           postId= -postId;
       }
       return jp.proceed(new Object[]{postId});
   }
}
