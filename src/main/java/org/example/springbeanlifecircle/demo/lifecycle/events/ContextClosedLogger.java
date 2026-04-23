package org.example.springbeanlifecircle.demo.lifecycle.events;

import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.stereotype.Component;

import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

/**
 * Слушатель закрытия контекста.
 *
 * <p>Показывает, что жизненный цикл контейнера включает не только создание и уничтожение
 * конкретных бинов, но и общие события уровня {@code ApplicationContext}.</p>
 */
@Component
public class ContextClosedLogger implements ApplicationListener<ContextClosedEvent> {

    @Override
    public void onApplicationEvent(ContextClosedEvent event) {
        LifecycleLog.record("CTX-CLOSE", "ContextClosedEvent from " + event.getApplicationContext().getClass().getSimpleName());
    }
}
