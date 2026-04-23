package org.example.springbeanlifecircle.demo.lifecycle.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;

import org.example.springbeanlifecircle.demo.lifecycle.beans.CacheStore;
import org.example.springbeanlifecircle.demo.lifecycle.beans.ConnectionClient;
import org.example.springbeanlifecircle.demo.lifecycle.beans.ConnectionSettings;
import org.example.springbeanlifecircle.demo.lifecycle.beans.LazyNotificationSender;
import org.example.springbeanlifecircle.demo.lifecycle.beans.ReportGenerator;
import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

/**
 * Явная конфигурация учебных бинов через {@code @Configuration} и {@code @Bean}.
 *
 * <p>Здесь сосредоточены примеры тех случаев, когда регистрацию бина удобнее описывать
 * программно: можно настроить {@code initMethod}, {@code destroyMethod}, {@code @DependsOn},
 * а также создать объект стороннего класса, который не размечен аннотациями Spring.</p>
 */
@Configuration
public class LifecycleDemoConfiguration {

    /**
     * Создает кэш как отдельный пользовательский бин.
     *
     * @return экземпляр {@link CacheStore}
     */
    @Bean
    public CacheStore auditCache() {
        LifecycleLog.record("CONFIG-BEAN", "@Bean auditCache() registration path via @Configuration");
        return new CacheStore();
    }

    /**
     * Создает внешний клиент подключения и задает явные методы инициализации и уничтожения.
     *
     * @param settings настройки подключения, внедряемые контейнером
     * @return экземпляр {@link ConnectionClient}
     */
    @Bean(initMethod = "connect", destroyMethod = "disconnect")
    @DependsOn("bootstrapRegistry")
    public ConnectionClient connectionClient(ConnectionSettings settings) {
        LifecycleLog.record("CONFIG-BEAN", "@Bean connectionClient() with initMethod/destroyMethod");
        return new ConnectionClient(settings);
    }

    /**
     * Создает главный singleton-бин проекта.
     *
     * <p>Метод отмечен {@code @DependsOn}, чтобы в логах был явно виден порядок старта
     * инфраструктурного бина и зависимых пользовательских компонентов.</p>
     *
     * @return экземпляр {@link ReportGenerator}
     */
    @Bean(initMethod = "customInit", destroyMethod = "customDestroy")
    @DependsOn({"bootstrapRegistry", "connectionClient"})
    public ReportGenerator reportGenerator(ConnectionClient connectionClient, CacheStore auditCache,
            LazyNotificationSender lazyNotificationSender) {
        LifecycleLog.record("CONFIG-BEAN", "@Bean reportGenerator() with explicit lifecycle methods");
        return new ReportGenerator(connectionClient, auditCache, lazyNotificationSender);
    }
}
