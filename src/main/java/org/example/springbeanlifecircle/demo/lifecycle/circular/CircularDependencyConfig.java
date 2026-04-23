package org.example.springbeanlifecircle.demo.lifecycle.circular;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Изолированная конфигурация для демонстрации циклической зависимости.
 *
 * <p>Она вынесена в отдельный профиль, чтобы намеренно неправильная схема зависимостей не ломала
 * основной учебный контекст приложения. Конструкторная зависимость здесь сделана циклической
 * специально, чтобы Spring Boot 3 отказался собирать такой граф бинов.</p>
 */
@Configuration
@Profile("circular-demo")
public class CircularDependencyConfig {

    /**
     * Первый бин в цикле.
     *
     * @param bridge второй бин, который зависит от первого
     * @return новый экземпляр {@link CircularInventoryLoader}
     */
    @Bean
    public CircularInventoryLoader circularInventoryLoader(CircularNotificationBridge bridge) {
        return new CircularInventoryLoader(bridge);
    }

    /**
     * Второй бин в цикле.
     *
     * @param loader первый бин, который зависит от второго
     * @return новый экземпляр {@link CircularNotificationBridge}
     */
    @Bean
    public CircularNotificationBridge circularNotificationBridge(CircularInventoryLoader loader) {
        return new CircularNotificationBridge(loader);
    }

    /**
     * Условный загрузчик инвентаря.
     */
    public static final class CircularInventoryLoader {
        public CircularInventoryLoader(CircularNotificationBridge bridge) {
        }
    }

    /**
     * Условный мост отправки уведомлений.
     */
    public static final class CircularNotificationBridge {
        public CircularNotificationBridge(CircularInventoryLoader loader) {
        }
    }
}
