package org.example.springbeanlifecircle.demo.lifecycle.circular;

import org.springframework.beans.factory.BeanCreationException;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.stereotype.Component;

import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

/**
 * Безопасно запускает отдельный дочерний контекст с циклической зависимостью.
 *
 * <p>Основное приложение при этом продолжает нормально работать. Такой прием позволяет
 * учебному проекту показать ошибочный сценарий, не превращая весь запуск в заведомо
 * падающее приложение.</p>
 */
@Component
public class CircularDependencyShowcase {

    /**
     * Пытается поднять отдельный контекст с циклической зависимостью и логирует ожидаемую ошибку.
     */
    public void runDemo() {
        LifecycleLog.record("CIRCULAR-START", "Starting isolated circular dependency demo with constructor injection");

        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
        context.getEnvironment().setActiveProfiles("circular-demo");
        context.register(CircularDependencyConfig.class);
        try {
            context.refresh();
        }
        catch (BeanCreationException ex) {
            LifecycleLog.record("CIRCULAR-FAIL", "Circular dependency rejected: " + ex.getMostSpecificCause().getClass().getSimpleName());
        }
        finally {
            context.close();
        }
    }
}
