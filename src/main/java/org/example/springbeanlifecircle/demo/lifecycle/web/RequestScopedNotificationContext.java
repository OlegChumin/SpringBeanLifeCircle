package org.example.springbeanlifecircle.demo.lifecycle.web;

import java.util.UUID;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;
import org.springframework.context.annotation.ScopedProxyMode;

import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

/**
 * Бин с областью видимости {@code request}.
 *
 * <p>Каждый HTTP-запрос получает собственный экземпляр этого объекта. Поскольку бин внедряется
 * в singleton-компонент, для него включен {@code scoped proxy}, иначе контейнер не смог бы
 * разрешить такую зависимость на этапе старта приложения.</p>
 */
@Component
@RequestScope(proxyMode = ScopedProxyMode.TARGET_CLASS)
public class RequestScopedNotificationContext {

    private final String requestId = UUID.randomUUID().toString();

    public RequestScopedNotificationContext() {
        LifecycleLog.record("REQUEST-CTOR", "RequestScopedNotificationContext constructor, requestId=" + requestId);
    }

    @PostConstruct
    void postConstruct() {
        LifecycleLog.record("REQUEST-POST", "RequestScopedNotificationContext @PostConstruct, requestId=" + requestId);
    }

    @PreDestroy
    void preDestroy() {
        LifecycleLog.record("REQUEST-PRE", "RequestScopedNotificationContext @PreDestroy, requestId=" + requestId);
    }

    /**
     * Возвращает идентификатор текущего request-scoped экземпляра.
     *
     * @return идентификатор объекта, уникальный в рамках запроса
     */
    public String requestId() {
        return requestId;
    }
}
