package org.example.springbeanlifecircle.demo.lifecycle.factory;

import java.util.UUID;

import org.springframework.beans.factory.BeanNameAware;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

/**
 * Демонстрация {@link FactoryBean}.
 *
 * <p>Spring управляет не только самим объектом-результатом, но и фабрикой, которая его создает.
 * Это один из самых важных моментов для понимания: бин с именем {@code expensiveReportEngine}
 * для потребителя означает продукт фабрики, а бин с именем {@code &expensiveReportEngine}
 * означает сам объект-фабрику.</p>
 */
@Component("expensiveReportEngine")
public class ExpensiveReportEngineFactoryBean implements FactoryBean<ExpensiveReportEngine>,
        InitializingBean, DisposableBean, BeanNameAware {

    private String beanName;
    private ExpensiveReportEngine singletonObject;

    public ExpensiveReportEngineFactoryBean() {
        LifecycleLog.record("FACTORY-CTOR", "FactoryBean constructor");
    }

    @Override
    public void setBeanName(String name) {
        this.beanName = name;
        LifecycleLog.record("FACTORY-AWARE", "FactoryBean BeanNameAware.setBeanName(" + name + ")");
    }

    @Override
    public void afterPropertiesSet() {
        LifecycleLog.record("FACTORY-INIT", "FactoryBean InitializingBean.afterPropertiesSet()");
    }

    @Override
    public ExpensiveReportEngine getObject() {
        if (singletonObject == null) {
            LifecycleLog.record("FACTORY-CREATE", "FactoryBean creating singleton product");
            singletonObject = new ExpensiveReportEngine(beanName + "-" + UUID.randomUUID());
        }
        return singletonObject;
    }

    @Override
    public Class<?> getObjectType() {
        return ExpensiveReportEngine.class;
    }

    @Override
    public boolean isSingleton() {
        return true;
    }

    @Override
    public void destroy() {
        LifecycleLog.record("FACTORY-DESTROY", "FactoryBean DisposableBean.destroy()");
    }
}
