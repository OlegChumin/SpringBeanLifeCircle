package org.example.springbeanlifecircle.demo.lifecycle.definition;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.stereotype.Component;

import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

/**
 * Демонстрация {@link BeanFactoryPostProcessor}.
 *
 * <p>Этот механизм работает раньше, чем контейнер начнет создавать обычные экземпляры бинов.
 * Поэтому здесь можно менять только метаданные: свойства, описание, scope, порядок
 * инициализации и другие настройки внутри {@link BeanDefinition}. Самих объектов на этой
 * стадии еще нет.</p>
 */
@Component
public class BeanDefinitionMutationPostProcessor implements BeanFactoryPostProcessor {

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        LifecycleLog.record("BFPP-START", "BeanFactoryPostProcessor started, bean instances are not created yet");

        BeanDefinition cacheDefinition = beanFactory.getBeanDefinition("auditCache");
        cacheDefinition.getPropertyValues().add("defaultTtlSeconds", 90);
        cacheDefinition.setDescription("TTL changed by BeanFactoryPostProcessor before instantiation");
        LifecycleLog.record("BFPP-MUTATE", "BeanDefinition for auditCache mutated: defaultTtlSeconds=90");

        BeanDefinition reportDefinition = beanFactory.getBeanDefinition("reportGenerator");
        LifecycleLog.record("BFPP-REPORT", "BeanDefinition reportGenerator role=" + reportDefinition.getRole());

        BeanDefinition internalAutowired = beanFactory.getBeanDefinition("org.springframework.context.annotation.internalAutowiredAnnotationProcessor");
        LifecycleLog.record("BFPP-INFRA", "Infrastructure bean role for internalAutowiredAnnotationProcessor=" + internalAutowired.getRole());
    }
}
