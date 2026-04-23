package org.example.springbeanlifecircle.demo.lifecycle.beans;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.stereotype.Component;

import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

/**
 * Singleton-координатор, который по запросу создает prototype-объекты.
 *
 * <p>Класс нужен, чтобы показать типичный production-паттерн: singleton не хранит один
 * prototype у себя в поле, а получает новый экземпляр через {@link ObjectProvider} тогда,
 * когда он действительно нужен.</p>
 */
@Component
public class PrototypeTaskManager {

    private final ObjectProvider<PrototypeTask> taskProvider;
    private final AutowireCapableBeanFactory beanFactory;

    public PrototypeTaskManager(ObjectProvider<PrototypeTask> taskProvider, AutowireCapableBeanFactory beanFactory) {
        this.taskProvider = taskProvider;
        this.beanFactory = beanFactory;
        LifecycleLog.record("PROTO-MANAGER-CTOR", "PrototypeTaskManager constructor");
    }

    /**
     * Запрашивает у контейнера новый экземпляр prototype-бина.
     *
     * @return новый объект {@link PrototypeTask}
     */
    public PrototypeTask createTask() {
        PrototypeTask task = taskProvider.getObject();
        LifecycleLog.record("PROTO-MANAGER-GET", "PrototypeTaskManager obtained new task " + task.taskId());
        return task;
    }

    /**
     * Явно завершает жизненный цикл prototype-объекта.
     *
     * <p>Этот метод важен для учебного примера, потому что показывает: если прототип держит
     * ресурсы, вызывающий код сам должен сказать контейнеру, что объект пора уничтожить.</p>
     *
     * @param task экземпляр prototype-бина, который нужно корректно завершить
     */
    public void destroyManually(PrototypeTask task) {
        LifecycleLog.record("PROTO-MANAGER-DESTROY", "Manual destruction requested for prototype " + task.taskId());
        beanFactory.destroyBean(task);
    }
}
