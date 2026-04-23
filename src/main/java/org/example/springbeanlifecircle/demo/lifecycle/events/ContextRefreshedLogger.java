package org.example.springbeanlifecircle.demo.lifecycle.events;

import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

/**
 * Слушатель события полного обновления и готовности контекста.
 *
 * <p>Это один из самых наглядных способов показать границу между фазой создания бинов
 * и фазой, когда контейнер уже считается запущенным.</p>
 */
@Component
public class ContextRefreshedLogger implements ApplicationListener<ContextRefreshedEvent> {

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        LifecycleLog.record("CTX-REFRESH", "ContextRefreshedEvent from " + event.getApplicationContext().getClass().getSimpleName());
    }
}
