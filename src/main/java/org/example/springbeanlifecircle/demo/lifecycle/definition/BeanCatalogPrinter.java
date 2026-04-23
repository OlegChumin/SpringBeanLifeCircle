package org.example.springbeanlifecircle.demo.lifecycle.definition;

import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

/**
 * Печатает несколько характерных определений бинов после запуска контекста.
 *
 * <p>Нужен, чтобы показать разницу между пользовательскими и инфраструктурными бинами:
 * у них разные роли в контейнере, и это видно через {@code BeanDefinition#getRole()}.</p>
 */
@Component
@ConditionalOnProperty(name = "demo.runners.enabled", havingValue = "true", matchIfMissing = true)
public class BeanCatalogPrinter implements ApplicationRunner {

    private final ConfigurableListableBeanFactory beanFactory;

    public BeanCatalogPrinter(ConfigurableListableBeanFactory beanFactory) {
        this.beanFactory = beanFactory;
    }

    @Override
    public void run(ApplicationArguments args) {
        logBean("reportGenerator");
        logBean("lifecycleTracingBeanPostProcessor");
        logBean("org.springframework.context.annotation.internalAutowiredAnnotationProcessor");
    }

    private void logBean(String beanName) {
        LifecycleLog.record("CATALOG", beanName + " role=" + beanFactory.getBeanDefinition(beanName).getRole()
                + ", type=" + beanFactory.getType(beanName));
    }
}
