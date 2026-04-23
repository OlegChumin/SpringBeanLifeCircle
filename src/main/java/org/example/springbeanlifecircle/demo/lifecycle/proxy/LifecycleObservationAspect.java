package org.example.springbeanlifecircle.demo.lifecycle.proxy;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

/**
 * Аспект для демонстрации AOP-прокси.
 *
 * <p>Сначала Spring создает и полностью инициализирует target-объект, а уже затем, на этапе
 * post-processing, может вернуть вместо него прокси. Этот аспект добавляет видимое поведение
 * вокруг метода, чтобы такая подмена была очевидна в логах.</p>
 */
@Aspect
@Component
public class LifecycleObservationAspect {

    @Around("@annotation(org.example.springbeanlifecircle.demo.lifecycle.proxy.ObservedLifecycleAction)")
    public Object observe(ProceedingJoinPoint joinPoint) throws Throwable {
        LifecycleLog.record("AOP-BEFORE", "Aspect before " + joinPoint.getSignature().toShortString());
        Object result = joinPoint.proceed();
        LifecycleLog.record("AOP-AFTER", "Aspect after " + joinPoint.getSignature().toShortString());
        return result;
    }
}
