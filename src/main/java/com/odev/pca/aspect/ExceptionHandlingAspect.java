package com.odev.pca.aspect;

import com.odev.pca.util.MetricsRegistry;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.DeclarePrecedence;
import org.aspectj.lang.annotation.Pointcut;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Hata yönetimi: servis katmanında fırlatılan tüm istisnaları merkezi olarak yakalar,
 * loglar ve hata sayacını artırır. İstisna çağırana aynen iletilir.
 *
 * Aspect sırası (en dıştan en içe): ExceptionHandling > Validation > Logging > Performance
 */
@Aspect
@DeclarePrecedence("ExceptionHandlingAspect, ValidationAspect, LoggingAspect, PerformanceAspect")
public class ExceptionHandlingAspect {

    private static final Logger LOG = Logger.getLogger("ExceptionAspect");

    @Pointcut("execution(public * com.odev.pca.service..*.*(..))")
    public void serviceMethods() {}

    @AfterThrowing(pointcut = "serviceMethods()", throwing = "ex")
    public void handle(JoinPoint jp, Throwable ex) {
        String method = jp.getSignature().getDeclaringType().getSimpleName() + "." + jp.getSignature().getName();
        MetricsRegistry.get().recordError(method);
        LOG.log(Level.SEVERE, "HATA @ " + method + " -> " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
    }
}
