package org.example.springbeanlifecircle.demo.lifecycle.beans;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

/**
 * Ленивый отправитель уведомлений.
 *
 * <p>Этот бин зарегистрирован в контейнере сразу, но его экземпляр не создается на этапе
 * общего старта приложения. Реальное создание происходит только в момент первого обращения.
 * Это помогает наглядно увидеть разницу между «бин известен контейнеру» и
 * «экземпляр уже создан».</p>
 */
@Lazy
@Component
public class LazyNotificationSender {

    public LazyNotificationSender() {
        LifecycleLog.record("LAZY-CTOR", "LazyNotificationSender constructor");
    }

    @PostConstruct
    void postConstruct() {
        LifecycleLog.record("LAZY-POST", "LazyNotificationSender @PostConstruct");
    }

    @PreDestroy
    void preDestroy() {
        LifecycleLog.record("LAZY-PRE", "LazyNotificationSender @PreDestroy");
    }

    /**
     * Имитирует отправку уведомления и тем самым принудительно инициализирует ленивый бин
     * при первом использовании.
     *
     * @param message текст уведомления
     */
    public void send(String message) {
        LifecycleLog.record("LAZY-SEND", "LazyNotificationSender send(): " + message);
    }
}
