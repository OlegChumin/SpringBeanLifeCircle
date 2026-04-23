package org.example.springbeanlifecircle.demo.lifecycle.common;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Централизованный журнал учебного проекта.
 *
 * <p>Класс нужен не ради «красивого логирования», а ради воспроизводимой демонстрации.
 * Каждый вызов получает возрастающий номер шага, поэтому по логам можно восстановить
 * реальный порядок фаз жизненного цикла бина, а тесты могут проверять этот порядок без
 * привязки к внутренним деталям логгера Spring.</p>
 *
 * <p>Логи сознательно делаются плоскими и очень явными: у каждой группы событий есть
 * свой короткий маркер, например {@code REPORT-POST}, {@code BPP-AFTER} или
 * {@code CTX-CLOSE}.</p>
 */
public final class LifecycleLog {

    private static final Logger log = LoggerFactory.getLogger(LifecycleLog.class);
    private static final AtomicInteger sequence = new AtomicInteger();
    private static final CopyOnWriteArrayList<String> events = new CopyOnWriteArrayList<>();

    private LifecycleLog() {
    }

    /**
     * Записывает очередное событие жизненного цикла.
     *
     * @param marker короткий уникальный префикс события, по которому удобно искать фазу
     * @param message человекочитаемое пояснение, что именно произошло
     */
    public static void record(String marker, String message) {
        int step = sequence.incrementAndGet();
        String line = "[LC-%03d][%s] %s".formatted(step, marker, message);
        events.add(line);
        log.info(line);
    }

    /**
     * Возвращает неизменяемую копию уже записанных событий.
     *
     * @return снимок лога на текущий момент
     */
    public static List<String> snapshot() {
        return List.copyOf(events);
    }

    /**
     * Полностью очищает журнал и сбрасывает счетчик шагов.
     *
     * <p>Это особенно полезно для интеграционных тестов, где важно проверять только события
     * текущего сценария, не смешивая их с логами предыдущих запусков контекста.</p>
     */
    public static void reset() {
        sequence.set(0);
        events.clear();
    }

    /**
     * Подсчитывает количество событий, содержащих заданный фрагмент.
     *
     * @param token фрагмент строки для поиска в записях
     * @return количество найденных событий
     */
    public static long countContaining(String token) {
        return events.stream().filter(entry -> entry.contains(token)).count();
    }
}
