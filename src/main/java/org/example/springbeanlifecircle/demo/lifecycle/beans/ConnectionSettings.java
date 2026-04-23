package org.example.springbeanlifecircle.demo.lifecycle.beans;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

/**
 * Небольшой singleton-компонент с настройками подключения.
 *
 * <p>Нужен как очень простой пример обычного {@code @Component}-бина, который проходит
 * базовый жизненный цикл без дополнительных ухищрений. На нем удобно показать, что даже
 * «обычный конфигурационный объект» создается, проходит post-processing, затем инициализируется
 * и позже корректно уничтожается вместе с контекстом.</p>
 */
@Component
public class ConnectionSettings {

    private final String endpoint = "https://demo-report-gateway.internal";

    public ConnectionSettings() {
        LifecycleLog.record("SETTINGS-CTOR", "ConnectionSettings constructor");
    }

    @PostConstruct
    void postConstruct() {
        LifecycleLog.record("SETTINGS-POST", "ConnectionSettings @PostConstruct, endpoint=" + endpoint);
    }

    @PreDestroy
    void preDestroy() {
        LifecycleLog.record("SETTINGS-PRE", "ConnectionSettings @PreDestroy");
    }

    /**
     * Возвращает условную точку подключения к внешнему сервису отчетов.
     *
     * @return адрес удаленного сервиса
     */
    public String endpoint() {
        return endpoint;
    }
}
