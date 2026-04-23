package org.example.springbeanlifecircle.demo.lifecycle.runners;

import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import org.example.springbeanlifecircle.demo.lifecycle.beans.PrototypeTask;
import org.example.springbeanlifecircle.demo.lifecycle.beans.PrototypeTaskManager;
import org.example.springbeanlifecircle.demo.lifecycle.beans.ReportGenerator;
import org.example.springbeanlifecircle.demo.lifecycle.circular.CircularDependencyShowcase;
import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;
import org.example.springbeanlifecircle.demo.lifecycle.factory.ExpensiveReportEngineFactoryBean;
import org.example.springbeanlifecircle.demo.lifecycle.proxy.ProxiedReportService;

/**
 * Сценарий демонстрации после старта приложения через {@link org.springframework.boot.ApplicationRunner}.
 *
 * <p>Здесь удобно показывать операции, которым нужен уже полностью готовый контекст:
 * обращение к ленивому бину, работа с прокси, ручное уничтожение prototype и получение
 * самого {@code FactoryBean} по имени с префиксом {@code &}.</p>
 */
@Component
@ConditionalOnProperty(name = "demo.runners.enabled", havingValue = "true", matchIfMissing = true)
public class LifecycleApplicationRunnerDemo implements ApplicationRunner {

    private final ReportGenerator reportGenerator;
    private final ProxiedReportService proxiedReportService;
    private final PrototypeTaskManager prototypeTaskManager;
    private final BeanFactory beanFactory;
    private final CircularDependencyShowcase circularDependencyShowcase;

    public LifecycleApplicationRunnerDemo(ReportGenerator reportGenerator,
            ProxiedReportService proxiedReportService,
            PrototypeTaskManager prototypeTaskManager,
            BeanFactory beanFactory,
            CircularDependencyShowcase circularDependencyShowcase) {
        this.reportGenerator = reportGenerator;
        this.proxiedReportService = proxiedReportService;
        this.prototypeTaskManager = prototypeTaskManager;
        this.beanFactory = beanFactory;
        this.circularDependencyShowcase = circularDependencyShowcase;
    }

    @Override
    public void run(ApplicationArguments args) {
        LifecycleLog.record("RUNNER-AR", "ApplicationRunner started");

        reportGenerator.notifyOps("lazy sender created on first real use");

        LifecycleLog.record("RUNNER-AR", "ProxiedReportService bean class=" + proxiedReportService.getClass().getName()
                + ", isProxy=" + AopUtils.isAopProxy(proxiedReportService));
        proxiedReportService.buildProxyAwareReport();

        PrototypeTask secondTask = prototypeTaskManager.createTask();
        secondTask.execute("application-runner-demo");
        prototypeTaskManager.destroyManually(secondTask);

        ExpensiveReportEngineFactoryBean factory = beanFactory.getBean("&expensiveReportEngine", ExpensiveReportEngineFactoryBean.class);
        LifecycleLog.record("RUNNER-AR", "FactoryBean itself obtained via '&': " + factory.getClass().getName());

        circularDependencyShowcase.runDemo();
        LifecycleLog.record("RUNNER-AR", "Use GET /demo/request-scope to observe request-scoped lifecycle");
    }
}
