package org.example.springbeanlifecircle.demo.lifecycle.processor;

import org.springframework.aop.support.AopUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.DestructionAwareBeanPostProcessor;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.PriorityOrdered;
import org.springframework.stereotype.Component;

import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

/**
 * Перехватывает уже созданные объекты на стадиях до и после инициализации,
 * а также перед уничтожением.
 *
 * <p>Это центральный пример разницы между post-processing метаданных и post-processing
 * самих объектов. Именно здесь можно увидеть реальный класс бина после инициализации,
 * а также отследить, был ли бин завернут в AOP-прокси.</p>
 */
@Component("lifecycleTracingBeanPostProcessor")
public class LifecycleTracingBeanPostProcessor implements BeanPostProcessor, DestructionAwareBeanPostProcessor, PriorityOrdered {

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        if (beanName.startsWith("org.springframework")) {
            return bean;
        }
        LifecycleLog.record("BPP-BEFORE", beanName + " before init, class=" + bean.getClass().getName());
        return bean;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (beanName.startsWith("org.springframework")) {
            return bean;
        }
        LifecycleLog.record("BPP-AFTER", beanName + " after init, class=" + bean.getClass().getName()
                + ", aopProxy=" + AopUtils.isAopProxy(bean));
        return bean;
    }

    @Override
    public void postProcessBeforeDestruction(Object bean, String beanName) throws BeansException {
        if (beanName.startsWith("org.springframework")) {
            return;
        }
        LifecycleLog.record("DBPP", beanName + " before destruction, class=" + bean.getClass().getName());
    }

    @Override
    public boolean requiresDestruction(Object bean) {
        return true;
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
