package org.example.springbeanlifecircle;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@EnableAspectJAutoProxy(proxyTargetClass = true)
/**
 * Точка входа в учебное приложение.
 *
 * <p>Здесь специально включен AOP на основе CGLIB, чтобы в проекте было проще показать,
 * как обычный пользовательский бин после стандартной инициализации может быть завернут
 * в прокси-объект и как это отражается в логах жизненного цикла.</p>
 */
public class SpringBeanLifeCircleApplication {

    /**
     * Запускает Spring Boot приложение и инициирует полный жизненный цикл контейнера:
     * регистрацию описаний бинов, создание singleton-объектов, публикацию событий,
     * выполнение runner-ов и последующее корректное завершение при закрытии контекста.
     *
     * @param args стандартные аргументы командной строки Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(SpringBeanLifeCircleApplication.class, args);
    }
}
