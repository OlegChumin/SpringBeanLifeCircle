package org.example.springbeanlifecircle.demo.lifecycle.web;

import org.springframework.stereotype.Component;

import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

/**
 * Singleton-фасад, который зависит от request-scoped бина.
 *
 * <p>Это один из самых полезных учебных примеров scoped proxy. В singleton нельзя внедрить
 * «живой» request-scoped объект напрямую, потому что при старте никакого HTTP-запроса еще нет.
 * Поэтому Spring внедряет прокси, а реальный target выбирается уже во время обработки запроса.</p>
 */
@Component
public class RequestScopedFacade {

    private final RequestScopedNotificationContext requestContext;

    public RequestScopedFacade(RequestScopedNotificationContext requestContext) {
        this.requestContext = requestContext;
        LifecycleLog.record("REQUEST-FACADE-CTOR", "RequestScopedFacade constructor, injected class=" + requestContext.getClass().getName());
    }

    /**
     * Возвращает сведения о текущем request-scoped target-объекте.
     *
     * @return значение идентификатора запроса и имя класса внедренного прокси
     */
    public RequestInfo currentRequest() {
        LifecycleLog.record("REQUEST-FACADE-RUN", "RequestScopedFacade using scoped proxy");
        return new RequestInfo(requestContext.requestId(), requestContext.getClass().getName());
    }

    /**
     * Небольшой DTO для ответа контроллера.
     *
     * @param requestId уникальный идентификатор request-scoped target-объекта
     * @param proxyClass реальный класс прокси, внедренного в singleton
     */
    public record RequestInfo(String requestId, String proxyClass) {
    }
}
