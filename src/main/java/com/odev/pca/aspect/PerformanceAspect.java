package com.odev.pca.aspect;

import com.odev.pca.util.MetricsRegistry;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

import java.util.logging.Logger;

/** Metot çağrı süresi ve yaklaşık bellek değişimini ölçer, MetricsRegistry'e kaydeder. */
@Aspect
public class PerformanceAspect {

    private static final Logger LOG = Logger.getLogger("PerformanceAspect");

    @Pointcut("execution(public * com.odev.pca.service..*.*(..))")
    public void serviceMethods() {}

    @Around("serviceMethods()")
    public Object measure(ProceedingJoinPoint pjp) throws Throwable {
        String method = pjp.getSignature().getDeclaringType().getSimpleName() + "." + pjp.getSignature().getName();
        long memBefore = usedMemory();
        long start = System.nanoTime();
        try {
            return pjp.proceed();
        } finally {
            long elapsed = System.nanoTime() - start;
            MetricsRegistry.get().recordCall(method, elapsed, usedMemory() - memBefore);
            LOG.info(String.format("[SÜRE] %s: %.3f ms", method, elapsed / 1e6));
        }
    }

    private long usedMemory() {
        Runtime rt = Runtime.getRuntime();
        return rt.totalMemory() - rt.freeMemory();
    }
}
