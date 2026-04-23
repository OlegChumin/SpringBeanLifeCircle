package org.example.springbeanlifecircle.demo.lifecycle.beans;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

import org.example.springbeanlifecircle.demo.lifecycle.common.LifecycleLog;

/**
 * Простой кэш, на котором удобно показывать разницу между метаданными бина и самим объектом.
 *
 * <p>Именно для этого бина {@code BeanFactoryPostProcessor} меняет значение свойства
 * {@code defaultTtlSeconds} еще до создания экземпляра. Благодаря этому в логах хорошо видно,
 * что сначала меняется {@code BeanDefinition}, а затем уже Spring создает объект и внедряет
 * обновленное значение свойства.</p>
 */
public class CacheStore {

    private final Map<String, String> entries = new ConcurrentHashMap<>();
    private int defaultTtlSeconds = 30;

    public CacheStore() {
        LifecycleLog.record("CACHE-CTOR", "CacheStore constructor, default TTL still default=" + defaultTtlSeconds);
    }

    /**
     * Сеттер оставлен специально для демонстрации property injection из {@code BeanDefinition}.
     *
     * @param defaultTtlSeconds TTL, который контейнер подставит на этапе настройки объекта
     */
    public void setDefaultTtlSeconds(int defaultTtlSeconds) {
        this.defaultTtlSeconds = defaultTtlSeconds;
        LifecycleLog.record("CACHE-PROP", "CacheStore property injected from BeanDefinition, ttl=" + defaultTtlSeconds);
    }

    @PostConstruct
    void postConstruct() {
        LifecycleLog.record("CACHE-POST", "CacheStore @PostConstruct, ttl=" + defaultTtlSeconds);
    }

    @PreDestroy
    void preDestroy() {
        LifecycleLog.record("CACHE-PRE", "CacheStore @PreDestroy");
    }

    /**
     * Возвращает значение из кэша или сохраняет переданное значение как вычисленный результат.
     *
     * @param key ключ кэша
     * @param value значение, которое нужно сохранить при первом обращении
     * @return значение из кэша
     */
    public String getOrLoad(String key, String value) {
        entries.putIfAbsent(key, value);
        return entries.get(key);
    }
}
