package az.musviq.bookservice.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Aspect
@Component
@Slf4j
public class LoggingAspect {
    @Pointcut("execution(* az.musviq.bookservice.service.impl.*.*(..))")
    public void serviceMethods(){
    }


    @Before("serviceMethods()")
    public void logBeforeService(JoinPoint joinPoint){
        String className=joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName=joinPoint.getSignature().getName();
        Object [] args=joinPoint.getArgs();

        log.info("[SERVICE] Calling {}.{} with args: {}",className,methodName, Arrays.toString(args));

    }

    @AfterReturning(value = "serviceMethods()",returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result){
        String className=joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName=joinPoint.getSignature().getName();

        log.info("[SERVICE] {}.{} returned: {}",className,methodName,result);

    }

    @AfterThrowing(pointcut = "serviceMethods()", throwing = "exception")
    public void logAfterThrowing(JoinPoint joinPoint, Exception exception){
        String className=joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName=joinPoint.getSignature().getName();

        log.error("[SERVICE] {}.{} threw exception: {}",className,methodName,exception.getMessage(),exception);
    }
}
