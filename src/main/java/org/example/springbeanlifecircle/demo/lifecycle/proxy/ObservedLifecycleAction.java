package org.example.springbeanlifecircle.demo.lifecycle.proxy;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Маркерная аннотация для методов, которые должны быть перехвачены учебным аспектом.
 *
 * <p>Благодаря собственной аннотации пример остается прозрачным: в коде сразу видно,
 * какой именно метод должен быть вызван через прокси.</p>
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ObservedLifecycleAction {
}
