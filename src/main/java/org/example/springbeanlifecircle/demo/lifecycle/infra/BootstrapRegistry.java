package org.example.springbeanlifecircle.demo.lifecycle.infra;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

/**
 * Небольшой инфраструктурный бин-ориентир.
 *
 * <p>На него завязаны {@code @DependsOn}-примеры, чтобы в логах был четко виден порядок
 * инициализации: сначала стартует этот «подготовительный» компонент, а уже потом бины,
 * которые явно указали зависимость от него.</p>
 */
@Component
public class BootstrapRegistry {

    public BootstrapRegistry() {
        LifecycleLog.record("BOOTSTRAP-CTOR", "BootstrapRegistry constructor");
    }

    @PostConstruct
    void postConstruct() {
        LifecycleLog.record("BOOTSTRAP-POST", "BootstrapRegistry @PostConstruct");
    }

    @PreDestroy
    void preDestroy() {
        LifecycleLog.record("BOOTSTRAP-PRE", "BootstrapRegistry @PreDestroy");
    }
}
