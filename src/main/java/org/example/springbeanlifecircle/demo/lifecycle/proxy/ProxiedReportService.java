package org.example.springbeanlifecircle.demo.lifecycle.proxy;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

/**
 * Целевой объект, который будет обернут AOP-прокси.
 *
 * <p>На нем важно заметить две вещи:</p>
 *
 * <ul>
 * <li>его собственные lifecycle callbacks вызываются как у обычного target-бина;</li>
 * <li>дополнительное аспектное поведение появляется только при вызове методов через прокси.</li>
 * </ul>
 */
@Component
public class ProxiedReportService {

    public ProxiedReportService() {
        LifecycleLog.record("PROXY-TARGET-CTOR", "ProxiedReportService target constructor");
    }

    @PostConstruct
    void postConstruct() {
        LifecycleLog.record("PROXY-TARGET-POST", "ProxiedReportService target @PostConstruct");
    }

    /**
     * Выполняет условную операцию генерации отчета, обернутую аспектом.
     *
     * @return результат работы целевого метода
     */
    @ObservedLifecycleAction
    public String buildProxyAwareReport() {
        LifecycleLog.record("PROXY-TARGET-RUN", "Target method executed inside proxied bean");
        return "proxy-aware-report";
    }

    @PreDestroy
    void preDestroy() {
        LifecycleLog.record("PROXY-TARGET-PRE", "ProxiedReportService target @PreDestroy");
    }
}
