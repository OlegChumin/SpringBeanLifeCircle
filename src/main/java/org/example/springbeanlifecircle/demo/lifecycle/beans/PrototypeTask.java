package org.example.springbeanlifecircle.demo.lifecycle.beans;

import java.util.UUID;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

/**
 * Короткоживущий prototype-объект.
 *
 * <p>На нем специально показано, что этапы создания и инициализации для prototype выполняются
 * полностью, а вот автоматическое уничтожение контейнер уже не берет на себя. Поэтому у класса
 * есть и {@code @PreDestroy}, и {@link DisposableBean}, но они вызовутся только при ручном
 * уничтожении через {@code AutowireCapableBeanFactory.destroyBean(...)}.</p>
 */
@Component
@Scope("prototype")
public class PrototypeTask implements DisposableBean {

    private final String taskId = UUID.randomUUID().toString();

    public PrototypeTask() {
        LifecycleLog.record("PROTO-CTOR", "PrototypeTask constructor, taskId=" + taskId);
    }

    @PostConstruct
    void postConstruct() {
        LifecycleLog.record("PROTO-POST", "PrototypeTask @PostConstruct, taskId=" + taskId);
    }

    /**
     * Выполняет условную разовую задачу.
     *
     * @param payload полезная нагрузка, которую удобно видеть в логах
     */
    public void execute(String payload) {
        LifecycleLog.record("PROTO-RUN", "PrototypeTask execute(), taskId=" + taskId + ", payload=" + payload);
    }

    @PreDestroy
    void preDestroy() {
        LifecycleLog.record("PROTO-PRE", "PrototypeTask @PreDestroy, taskId=" + taskId);
    }

    @Override
    public void destroy() {
        LifecycleLog.record("PROTO-DESTROY", "PrototypeTask DisposableBean.destroy(), taskId=" + taskId);
    }

    /**
     * Возвращает уникальный идентификатор экземпляра prototype-бина.
     *
     * @return идентификатор текущего объекта
     */
    public String taskId() {
        return taskId;
    }
}
