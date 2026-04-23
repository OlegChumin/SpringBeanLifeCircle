package org.example.springbeanlifecircle.demo.lifecycle.beans;

import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

/**
 * Условный внешний клиент подключения к удаленному ресурсу.
 *
 * <p>Класс намеренно не помечен как {@code @Component}. Он регистрируется через
 * {@code @Bean}, чтобы на живом примере показать две вещи:</p>
 *
 * <ul>
 * <li>как Spring управляет созданием сторонних объектов, которые мы не хотим или не можем
 *     аннотировать;</li>
 * <li>как работают {@code initMethod} и {@code destroyMethod} в конфигурации.</li>
 * </ul>
 */
public class ConnectionClient {

    private final ConnectionSettings settings;
    private boolean connected;

    public ConnectionClient(ConnectionSettings settings) {
        this.settings = settings;
        LifecycleLog.record("CLIENT-CTOR", "ConnectionClient constructor, endpoint=" + settings.endpoint());
    }

    /**
     * Имитирует открытие соединения после полной сборки бина.
     *
     * <p>Метод вызывается контейнером как {@code initMethod}. Это хорошо демонстрирует,
     * что жизненный цикл можно настроить даже для класса, который ничего не знает о Spring.</p>
     */
    public void connect() {
        connected = true;
        LifecycleLog.record("CLIENT-INIT", "ConnectionClient initMethod connect()");
    }

    /**
     * Имитирует корректное закрытие соединения.
     *
     * <p>Метод вызывается контейнером как {@code destroyMethod} при закрытии контекста.</p>
     */
    public void disconnect() {
        connected = false;
        LifecycleLog.record("CLIENT-DESTROY", "ConnectionClient destroyMethod disconnect()");
    }

    /**
     * Возвращает условные данные для построения отчета.
     *
     * @return строка, в которой видно, был ли клиент уже инициализирован
     */
    public String fetchReportData() {
        return "live-data-from-" + settings.endpoint() + "-connected=" + connected;
    }
}
