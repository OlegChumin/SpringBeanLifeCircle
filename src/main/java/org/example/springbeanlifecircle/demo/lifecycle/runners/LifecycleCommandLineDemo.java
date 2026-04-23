package org.example.springbeanlifecircle.demo.lifecycle.runners;

import org.springframework.beans.factory.BeanFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import org.example.springbeanlifecircle.demo.lifecycle.beans.PrototypeTask;
import org.example.springbeanlifecircle.demo.lifecycle.beans.PrototypeTaskManager;
import org.example.springbeanlifecircle.demo.lifecycle.beans.ReportGenerator;
import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;
import org.example.springbeanlifecircle.demo.lifecycle.factory.ExpensiveReportEngine;

/**
 * Сценарий демонстрации через {@link org.springframework.boot.CommandLineRunner}.
 *
 * <p>Он запускается уже после инициализации контекста и нужен для живой «прикладной» части
 * проекта: сгенерировать отчет, запросить prototype-задачу и показать продукт фабрики.</p>
 */
@Component
@ConditionalOnProperty(name = "demo.runners.enabled", havingValue = "true", matchIfMissing = true)
public class LifecycleCommandLineDemo implements CommandLineRunner {

    private final ReportGenerator reportGenerator;
    private final PrototypeTaskManager prototypeTaskManager;
    private final BeanFactory beanFactory;

    public LifecycleCommandLineDemo(ReportGenerator reportGenerator,
            PrototypeTaskManager prototypeTaskManager,
            BeanFactory beanFactory) {
        this.reportGenerator = reportGenerator;
        this.prototypeTaskManager = prototypeTaskManager;
        this.beanFactory = beanFactory;
    }

    @Override
    public void run(String... args) {
        LifecycleLog.record("RUNNER-CLR", "CommandLineRunner started");

        String report = reportGenerator.generateMonthlyReport();
        LifecycleLog.record("RUNNER-CLR", "Report payload=" + report);

        PrototypeTask prototypeTask = prototypeTaskManager.createTask();
        prototypeTask.execute("command-line-demo");
        LifecycleLog.record("RUNNER-CLR", "Closing context later will NOT destroy prototype automatically");

        ExpensiveReportEngine engine = beanFactory.getBean(ExpensiveReportEngine.class);
        LifecycleLog.record("RUNNER-CLR", "FactoryBean product obtained, engineId=" + engine.engineId());
    }
}
