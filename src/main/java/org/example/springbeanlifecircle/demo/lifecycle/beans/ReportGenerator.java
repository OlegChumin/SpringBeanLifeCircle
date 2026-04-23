package org.example.springbeanlifecircle.demo.lifecycle.beans;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.BeanNameAware;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.annotation.Lazy;

import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

/**
 * Главный учебный singleton-бин проекта.
 *
 * <p>Именно на нем собраны почти все классические lifecycle-механизмы Spring:</p>
 *
 * <ul>
 * <li>конструктор и внедрение зависимостей;</li>
 * <li>{@code BeanNameAware}, {@code BeanFactoryAware}, {@code ApplicationContextAware};</li>
 * <li>{@code @PostConstruct};</li>
 * <li>{@link InitializingBean};</li>
 * <li>custom {@code initMethod};</li>
 * <li>{@link SmartInitializingSingleton};</li>
 * <li>{@code @PreDestroy};</li>
 * <li>{@link DisposableBean};</li>
 * <li>custom {@code destroyMethod}.</li>
 * </ul>
 *
 * <p>При этом пример остается прикладным: бин действительно собирает «отчет» из клиента,
 * кэша и отправителя уведомлений.</p>
 */
public class ReportGenerator implements BeanNameAware, BeanFactoryAware, ApplicationContextAware,
        InitializingBean, DisposableBean, SmartInitializingSingleton {

    private final ConnectionClient connectionClient;
    private final CacheStore cacheStore;
    private final LazyNotificationSender lazyNotificationSender;
    private String beanName;

    public ReportGenerator(ConnectionClient connectionClient, CacheStore cacheStore,
            @Lazy LazyNotificationSender lazyNotificationSender) {
        this.connectionClient = connectionClient;
        this.cacheStore = cacheStore;
        this.lazyNotificationSender = lazyNotificationSender;
        LifecycleLog.record("REPORT-CTOR", "ReportGenerator constructor");
    }

    @Override
    public void setBeanName(String name) {
        this.beanName = name;
        LifecycleLog.record("REPORT-AWARE-NAME", "BeanNameAware.setBeanName(" + name + ")");
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        LifecycleLog.record("REPORT-AWARE-FACTORY", "BeanFactoryAware.setBeanFactory(" + beanFactory.getClass().getSimpleName() + ")");
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        LifecycleLog.record("REPORT-AWARE-CONTEXT", "ApplicationContextAware.setApplicationContext(" + applicationContext.getClass().getSimpleName() + ")");
    }

    @PostConstruct
    void postConstruct() {
        LifecycleLog.record("REPORT-POST", "@PostConstruct on ReportGenerator");
    }

    @Override
    public void afterPropertiesSet() {
        LifecycleLog.record("REPORT-AFTER-PROPS", "InitializingBean.afterPropertiesSet()");
    }

    public void customInit() {
        LifecycleLog.record("REPORT-CUSTOM-INIT", "custom initMethod customInit()");
    }

    @Override
    public void afterSingletonsInstantiated() {
        LifecycleLog.record("REPORT-SMART-SINGLETON", "SmartInitializingSingleton.afterSingletonsInstantiated()");
    }

    /**
     * Имитация основной бизнес-операции singleton-бина.
     *
     * @return текст условного отчета
     */
    public String generateMonthlyReport() {
        String payload = cacheStore.getOrLoad(beanName, connectionClient.fetchReportData());
        LifecycleLog.record("REPORT-RUN", "ReportGenerator.generateMonthlyReport() returned payload");
        return payload;
    }

    /**
     * Показывает, что первое обращение к ленивой зависимости приводит к ее реальному созданию.
     *
     * @param message текст уведомления для отправки
     */
    public void notifyOps(String message) {
        lazyNotificationSender.send(message);
        LifecycleLog.record("REPORT-LAZY-USE", "ReportGenerator forced lazy bean initialization");
    }

    @PreDestroy
    void preDestroy() {
        LifecycleLog.record("REPORT-PRE", "@PreDestroy on ReportGenerator");
    }

    @Override
    public void destroy() {
        LifecycleLog.record("REPORT-DESTROY", "DisposableBean.destroy()");
    }

    public void customDestroy() {
        LifecycleLog.record("REPORT-CUSTOM-DESTROY", "custom destroyMethod customDestroy()");
    }
}
