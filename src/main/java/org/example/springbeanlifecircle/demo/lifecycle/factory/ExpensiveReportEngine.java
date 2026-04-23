package org.example.springbeanlifecircle.demo.lifecycle.factory;

import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

/**
 * Дорогой в создании объект, который контейнер получает не напрямую, а через {@link org.springframework.beans.factory.FactoryBean}.
 *
 * <p>Такой пример нужен, чтобы отделить жизненный цикл фабрики от жизненного цикла продукта,
 * который эта фабрика создает.</p>
 */
public class ExpensiveReportEngine {

    private final String engineId;

    public ExpensiveReportEngine(String engineId) {
        this.engineId = engineId;
        LifecycleLog.record("FACTORY-PRODUCT-CTOR", "ExpensiveReportEngine constructor, engineId=" + engineId);
    }

    /**
     * Возвращает идентификатор созданного экземпляра движка.
     *
     * @return идентификатор продукта, удобный для сравнения в логах
     */
    public String engineId() {
        return engineId;
    }
}
