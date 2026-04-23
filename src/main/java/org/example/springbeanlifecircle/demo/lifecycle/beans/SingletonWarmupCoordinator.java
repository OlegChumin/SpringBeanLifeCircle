package org.example.springbeanlifecircle.demo.lifecycle.beans;

import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.stereotype.Component;

import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

/**
 * Дополнительный пример {@link SmartInitializingSingleton}.
 *
 * <p>В отличие от {@link ReportGenerator}, этот бин не занимается бизнес-логикой. Его задача
 * чисто учебная: показать, что колбэк {@code afterSingletonsInstantiated()} может использоваться
 * как отдельный механизм «финального прогрева» после того, как все обычные singleton-бины уже
 * созданы и инициализированы.</p>
 */
@Component
public class SingletonWarmupCoordinator implements SmartInitializingSingleton {

    public SingletonWarmupCoordinator() {
        LifecycleLog.record("WARMUP-CTOR", "SingletonWarmupCoordinator constructor");
    }

    @Override
    public void afterSingletonsInstantiated() {
        LifecycleLog.record("WARMUP-SMART", "SingletonWarmupCoordinator.afterSingletonsInstantiated()");
    }
}
