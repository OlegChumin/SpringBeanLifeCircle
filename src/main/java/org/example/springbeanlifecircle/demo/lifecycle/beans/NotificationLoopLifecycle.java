package org.example.springbeanlifecircle.demo.lifecycle.beans;

import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

/**
 * Демонстрация интерфейса {@link org.springframework.context.SmartLifecycle}.
 *
 * <p>В отличие от {@code @PostConstruct}/{@code @PreDestroy}, этот механизм управляет не просто
 * инициализацией объекта, а фазами запуска и остановки компонента после того, как контекст уже
 * собран. В реальных системах так часто оформляют запуск фоновых потребителей сообщений,
 * poller-ов, адаптеров и других долгоживущих процессов.</p>
 */
@Component
public class NotificationLoopLifecycle implements SmartLifecycle {

    private volatile boolean running;

    public NotificationLoopLifecycle() {
        LifecycleLog.record("SMART-LC-CTOR", "NotificationLoopLifecycle constructor");
    }

    @Override
    public void start() {
        running = true;
        LifecycleLog.record("SMART-LC-START", "SmartLifecycle.start()");
    }

    @Override
    public void stop() {
        running = false;
        LifecycleLog.record("SMART-LC-STOP", "SmartLifecycle.stop()");
    }

    @Override
    public void stop(Runnable callback) {
        stop();
        callback.run();
        LifecycleLog.record("SMART-LC-CALLBACK", "SmartLifecycle stop callback invoked");
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    @Override
    public boolean isAutoStartup() {
        return true;
    }

    @Override
    public int getPhase() {
        return 100;
    }
}
