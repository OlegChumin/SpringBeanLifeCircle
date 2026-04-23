package org.example.springbeanlifecircle.demo.lifecycle.web;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * HTTP-контроллер для демонстрации request scope.
 *
 * <p>Один запрос к этому контроллеру соответствует одному request-scoped target-объекту.
 * Повторный запрос создаст уже другой экземпляр, что видно по новому идентификатору запроса.</p>
 */
@RestController
public class LifecycleDemoController {

    private final RequestScopedFacade requestScopedFacade;

    public LifecycleDemoController(RequestScopedFacade requestScopedFacade) {
        this.requestScopedFacade = requestScopedFacade;
    }

    /**
     * Возвращает сведения о текущем request-scoped объекте.
     *
     * @return идентификатор запроса и имя прокси-класса
     */
    @GetMapping("/demo/request-scope")
    public Map<String, String> requestScope() {
        RequestScopedFacade.RequestInfo info = requestScopedFacade.currentRequest();
        return Map.of(
                "requestId", info.requestId(),
                "proxyClass", info.proxyClass());
    }
}
