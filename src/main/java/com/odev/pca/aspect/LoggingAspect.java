package com.odev.pca.aspect;

import com.odev.pca.util.Summaries;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

import java.util.logging.Logger;

/** İşlem adımlarının loglanması: metot girişi (parametre özeti) ve çıkışı (dönüş özeti). */
@Aspect
public class LoggingAspect {

    private static final Logger LOG = Logger.getLogger("LoggingAspect");

    @Pointcut("execution(public * com.odev.pca.service..*.*(..))")
    public void serviceMethods() {}

    @Around("serviceMethods()")
    public Object log(ProceedingJoinPoint pjp) throws Throwable {
        String method = pjp.getSignature().getDeclaringType().getSimpleName() + "." + pjp.getSignature().getName();
        LOG.info("[GİRİŞ] " + method + Summaries.of(pjp.getArgs()));
        Object result = pjp.proceed();
        LOG.info("[ÇIKIŞ] " + method + " -> " + (result == null ? "void/null" : Summaries.of(result)));
        return result;
    }
}
