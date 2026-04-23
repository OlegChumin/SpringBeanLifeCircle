# Учебный проект: жизненный цикл Spring Bean

Подробный учебный проект на `Spring Boot 3.5.12` и `Java 21`, который показывает жизненный цикл бина Spring не на абстрактных сервисах, а на понятных прикладных примерах: клиент подключения, кэш, генератор отчетов, отправка уведомлений, prototype-задачи, request scope, `FactoryBean`, AOP-прокси и события контейнера.

Проект специально сделан «прозрачным»:

- каждый важный шаг пишет отдельный лог с уникальным префиксом;
- примеры разнесены по пакетам по темам;
- в коде есть поясняющий JavaDoc на русском;
- есть интеграционные тесты, подтверждающие порядок ключевых lifecycle-хуков.

## Что показывает проект

В проекте на живых примерах показано:

- как бин регистрируется в контейнере;
- как создается экземпляр;
- как происходит внедрение зависимостей;
- как работают `Aware`-интерфейсы;
- как срабатывают `BeanPostProcessor`;
- как работают `@PostConstruct`, `InitializingBean`, custom `initMethod`;
- как работают `@PreDestroy`, `DisposableBean`, custom `destroyMethod`;
- чем singleton отличается от prototype;
- почему destroy для prototype не вызывается автоматически;
- как ведет себя request scope;
- как работает scoped proxy;
- как меняется картина lifecycle при использовании AOP proxy;
- как влияют `@Lazy` и `@DependsOn`;
- что происходит при circular dependency в стиле Spring Boot 3;
- как работает `FactoryBean`;
- чем отличаются пользовательские и инфраструктурные бины;
- что происходит на уровне `ApplicationContext refresh/close`.

## Структура проекта

Основной пакет проекта: `org.example.springbeanlifecircle.demo.lifecycle`

- `common` — общий журнал событий жизненного цикла.
- `config` — конфигурация через `@Configuration` и `@Bean`.
- `definition` — работа с `BeanDefinition` и ролями бинов.
- `processor` — `BeanPostProcessor` и `DestructionAwareBeanPostProcessor`.
- `infra` — вспомогательный инфраструктурный бин для демонстрации порядка старта.
- `beans` — основные примеры singleton/prototype и lifecycle callbacks.
- `factory` — пример `FactoryBean` и объекта, который он создает.
- `proxy` — пример AOP и момента появления прокси.
- `web` — request scope и scoped proxy.
- `events` — слушатели событий `ContextRefreshedEvent` и `ContextClosedEvent`.
- `runners` — сценарии через `CommandLineRunner` и `ApplicationRunner`.
- `circular` — изолированная демонстрация циклической зависимости.

## Как запускать

Обычный запуск приложения:

```bash
./gradlew bootRun
```

Запуск тестов:

```bash
./gradlew test
```

Проверка request scope через HTTP:

```bash
curl http://localhost:8080/demo/request-scope
curl http://localhost:8080/demo/request-scope
```

## Теория простым языком

### 1. Жизненный цикл начинается не с объекта, а с описания

Spring сначала собирает не сам объект, а описание будущего бина — `BeanDefinition`.
В этом описании хранится:

- имя бина;
- класс;
- scope;
- флаг lazy/non-lazy;
- список зависимостей;
- init/destroy callbacks;
- дополнительные метаданные.

Пока контейнер работает только с `BeanDefinition`, реального Java-объекта еще нет.

### 2. Где меняются метаданные, а где меняется объект

`BeanFactoryPostProcessor` работает до создания объектов.
Он меняет именно описание бина: свойства, scope, depends-on, роль, описание.

`BeanPostProcessor` работает уже с готовым объектом.
Он может:

- что-то сделать до инициализации;
- что-то сделать после инициализации;
- вернуть не исходный объект, а обертку или прокси.

Именно это различие — один из самых частых вопросов на собеседовании.

### 3. Базовый порядок жизненного цикла singleton-бина

Упрощенно lifecycle singleton-бина выглядит так:

1. Регистрируется `BeanDefinition`.
2. Выполняются `BeanFactoryPostProcessor`.
3. Создается экземпляр бина.
4. Внедряются зависимости.
5. Вызываются `Aware`-интерфейсы.
6. `BeanPostProcessor#postProcessBeforeInitialization`.
7. `@PostConstruct`.
8. `InitializingBean#afterPropertiesSet`.
9. custom `initMethod`.
10. `BeanPostProcessor#postProcessAfterInitialization`.
11. На этой стадии часто появляется proxy.
12. После создания всех singleton срабатывает `SmartInitializingSingleton`.
13. После `context.refresh()` публикуется `ContextRefreshedEvent`.
14. Запускаются `SmartLifecycle`-бины.
15. Выполняются `CommandLineRunner` и `ApplicationRunner`.
16. При остановке контекста публикуется `ContextClosedEvent`.
17. Срабатывает `DestructionAwareBeanPostProcessor`.
18. Вызывается `@PreDestroy`.
19. Вызывается `DisposableBean.destroy()`.
20. Вызывается custom `destroyMethod`.

### 4. Что меняется для prototype

Prototype проходит:

- создание;
- внедрение зависимостей;
- `Aware`;
- `BeanPostProcessor`;
- init callbacks.

Но после выдачи объекта вызывающему коду контейнер перестает его сопровождать.
Поэтому destroy для prototype автоматически не вызывается.

Если у prototype есть ресурсы, которые нужно освобождать, это обязанность кода, который этот объект запросил.

### 5. Где появляются proxy

На практике proxy чаще всего появляется после основной инициализации, в фазе `postProcessAfterInitialization`.

Из этого следуют важные выводы:

- `@PostConstruct` работает на target-объекте;
- `afterPropertiesSet()` работает на target-объекте;
- custom `initMethod` тоже работает на target-объекте;
- после этого Spring может вернуть уже не target, а proxy;
- при `getBean()` или внедрении зависимости вы нередко работаете уже с proxy-классом.

В проекте это видно на `ProxiedReportService` и `LifecycleObservationAspect`.

## Где смотреть каждый этап в коде

### Регистрация бинов

- Через `@Component`: [ConnectionSettings.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/beans/ConnectionSettings.java:1), [LazyNotificationSender.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/beans/LazyNotificationSender.java:1), [PrototypeTask.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/beans/PrototypeTask.java:1), [ProxiedReportService.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/proxy/ProxiedReportService.java:1), [RequestScopedNotificationContext.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/web/RequestScopedNotificationContext.java:1)
- Через `@Bean`: [LifecycleDemoConfiguration.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/config/LifecycleDemoConfiguration.java:1)

### Изменение описания бина до создания объекта

- [BeanDefinitionMutationPostProcessor.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/definition/BeanDefinitionMutationPostProcessor.java:1)

### Перехват уже созданного объекта

- [LifecycleTracingBeanPostProcessor.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/processor/LifecycleTracingBeanPostProcessor.java:1)

### Полный singleton lifecycle

- [ReportGenerator.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/beans/ReportGenerator.java:1)

### `@Lazy`

- [LazyNotificationSender.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/beans/LazyNotificationSender.java:1)
- использование ленивого бина: метод `notifyOps(...)` в [ReportGenerator.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/beans/ReportGenerator.java:1)

### `@DependsOn`

- методы `connectionClient(...)` и `reportGenerator(...)` в [LifecycleDemoConfiguration.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/config/LifecycleDemoConfiguration.java:1)
- целевой инфраструктурный бин: [BootstrapRegistry.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/infra/BootstrapRegistry.java:1)

### Prototype и ручное уничтожение

- [PrototypeTask.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/beans/PrototypeTask.java:1)
- [PrototypeTaskManager.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/beans/PrototypeTaskManager.java:1)

### `FactoryBean`

- [ExpensiveReportEngineFactoryBean.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/factory/ExpensiveReportEngineFactoryBean.java:1)
- [ExpensiveReportEngine.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/factory/ExpensiveReportEngine.java:1)

### AOP proxy

- [ObservedLifecycleAction.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/proxy/ObservedLifecycleAction.java:1)
- [LifecycleObservationAspect.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/proxy/LifecycleObservationAspect.java:1)
- [ProxiedReportService.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/proxy/ProxiedReportService.java:1)

### Request scope и scoped proxy

- [RequestScopedNotificationContext.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/web/RequestScopedNotificationContext.java:1)
- [RequestScopedFacade.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/web/RequestScopedFacade.java:1)
- [LifecycleDemoController.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/web/LifecycleDemoController.java:1)

### События `refresh/close`

- [ContextRefreshedLogger.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/events/ContextRefreshedLogger.java:1)
- [ContextClosedLogger.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/events/ContextClosedLogger.java:1)

### Circular dependency

- [CircularDependencyConfig.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/circular/CircularDependencyConfig.java:1)
- [CircularDependencyShowcase.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/main/java/org/example/springbeanlifecircle/demo/lifecycle/circular/CircularDependencyShowcase.java:1)

## Разница между `BeanFactoryPostProcessor` и `BeanPostProcessor`

### `BeanFactoryPostProcessor`

Работает с метаданными.

На этой стадии:

- еще нет экземпляров пользовательских бинов;
- можно менять `BeanDefinition`;
- нельзя модифицировать уже созданный объект, потому что его еще не существует.

Пример в проекте:

- `BeanDefinitionMutationPostProcessor` меняет описание бина `auditCache` и подставляет ему `defaultTtlSeconds=90`.

### `BeanPostProcessor`

Работает уже с объектом.

На этой стадии:

- экземпляр бина уже создан;
- зависимости уже внедрены;
- можно выполнить логику до и после инициализации;
- можно заменить исходный объект на прокси.

Пример в проекте:

- `LifecycleTracingBeanPostProcessor` логирует класс объекта до и после инициализации и показывает, стал ли бин прокси.

Коротко:

- `BeanFactoryPostProcessor` меняет описание;
- `BeanPostProcessor` меняет или оборачивает объект.

## Что вызывается раньше, что позже

Для обычного singleton-бина порядок важен:

1. Конструктор
2. Внедрение зависимостей
3. `BeanNameAware`
4. `BeanFactoryAware`
5. `ApplicationContextAware`
6. `BeanPostProcessor#postProcessBeforeInitialization`
7. `@PostConstruct`
8. `InitializingBean#afterPropertiesSet`
9. custom `initMethod`
10. `BeanPostProcessor#postProcessAfterInitialization`
11. `SmartInitializingSingleton`

При завершении:

1. `ContextClosedEvent`
2. `DestructionAwareBeanPostProcessor`
3. `@PreDestroy`
4. `DisposableBean.destroy()`
5. custom `destroyMethod`

## Какие хуки чаще реально используют в production

Чаще всего:

- конструкторное внедрение зависимостей;
- `@Configuration` и `@Bean` для внешних клиентов и библиотек;
- `@PostConstruct` для короткой локальной инициализации;
- `@PreDestroy` для остановки ресурсов;
- AOP и прокси через готовую инфраструктуру Spring;
- `SmartLifecycle`, если действительно нужно управлять фазами запуска и остановки фонового компонента.

Реже и аккуратно:

- `BeanPostProcessor`;
- `BeanFactoryPostProcessor`;
- `FactoryBean`;
- `Aware`-интерфейсы.

Лучше не использовать без явной причины:

- `BeanFactoryAware`, `ApplicationContextAware`, `BeanNameAware` в прикладной логике;
- `InitializingBean` и `DisposableBean`, если хватает аннотаций;
- циклические зависимости;
- prototype для объектов с ресурсами без понятного владельца;
- `@Lazy` как способ спрятать архитектурную проблему.

## Подводные камни

- `@Lazy` не откладывает регистрацию бина, он откладывает только создание экземпляра.
- `@DependsOn` задает порядок старта, но не заменяет обычное внедрение зависимостей.
- У prototype destroy автоматически не вызывается.
- AOP может поменять фактический класс бина, который вы видите в рантайме.
- Scoped proxy выглядит как singleton-зависимость, но target-объект выбирается из нужного scope при реальном вызове.
- `BeanPostProcessor` видит не только пользовательские, но и инфраструктурные бины.
- Constructor-based circular dependency в стиле Spring Boot 3 по умолчанию запрещена.

## Ожидаемый пример порядка логов при старте

```text
[LC-001][BFPP-START] BeanFactoryPostProcessor started, bean instances are not created yet
[LC-002][BFPP-MUTATE] BeanDefinition for auditCache mutated: defaultTtlSeconds=90
[LC-003][BOOTSTRAP-CTOR] BootstrapRegistry constructor
[LC-004][BOOTSTRAP-POST] BootstrapRegistry @PostConstruct
[LC-005][CONFIG-BEAN] @Bean connectionClient() with initMethod/destroyMethod
[LC-006][CLIENT-CTOR] ConnectionClient constructor, endpoint=https://demo-report-gateway.internal
[LC-007][CLIENT-INIT] ConnectionClient initMethod connect()
[LC-008][CONFIG-BEAN] @Bean reportGenerator() with explicit lifecycle methods
[LC-009][REPORT-CTOR] ReportGenerator constructor
[LC-010][REPORT-AWARE-NAME] BeanNameAware.setBeanName(reportGenerator)
[LC-011][REPORT-AWARE-FACTORY] BeanFactoryAware.setBeanFactory(DefaultListableBeanFactory)
[LC-012][REPORT-AWARE-CONTEXT] ApplicationContextAware.setApplicationContext(...)
[LC-013][BPP-BEFORE] reportGenerator before init, class=...
[LC-014][REPORT-POST] @PostConstruct on ReportGenerator
[LC-015][REPORT-AFTER-PROPS] InitializingBean.afterPropertiesSet()
[LC-016][REPORT-CUSTOM-INIT] custom initMethod customInit()
[LC-017][BPP-AFTER] reportGenerator after init, class=..., aopProxy=false
[LC-018][REPORT-SMART-SINGLETON] SmartInitializingSingleton.afterSingletonsInstantiated()
[LC-019][SMART-LC-START] SmartLifecycle.start()
[LC-020][CTX-REFRESH] ContextRefreshedEvent ...
```

## Ожидаемый пример порядка логов при остановке

```text
[LC-101][CTX-CLOSE] ContextClosedEvent ...
[LC-102][SMART-LC-STOP] SmartLifecycle.stop()
[LC-103][SMART-LC-CALLBACK] SmartLifecycle stop callback invoked
[LC-104][DBPP] reportGenerator before destruction, class=...
[LC-105][REPORT-PRE] @PreDestroy on ReportGenerator
[LC-106][REPORT-DESTROY] DisposableBean.destroy()
[LC-107][REPORT-CUSTOM-DESTROY] custom destroyMethod customDestroy()
[LC-108][CLIENT-DESTROY] ConnectionClient destroyMethod disconnect()
```

## Все классы и зачем они нужны

- `SpringBeanLifeCircleApplication` — точка входа и включение AOP.
- `LifecycleLog` — единый лог и счетчик шагов жизненного цикла.
- `LifecycleDemoConfiguration` — регистрация бинов через `@Bean`.
- `BeanDefinitionMutationPostProcessor` — изменение `BeanDefinition` до создания объекта.
- `BeanCatalogPrinter` — вывод ролей пользовательских и инфраструктурных бинов.
- `LifecycleTracingBeanPostProcessor` — перехват до/после инициализации и перед уничтожением.
- `BootstrapRegistry` — опорный инфраструктурный бин для `@DependsOn`.
- `ConnectionSettings` — настройки подключения как обычный singleton-компонент.
- `ConnectionClient` — внешний клиент с `initMethod/destroyMethod`.
- `CacheStore` — кэш, чье описание меняется через `BeanFactoryPostProcessor`.
- `ReportGenerator` — главный учебный singleton с полным набором lifecycle callbacks.
- `LazyNotificationSender` — пример `@Lazy`.
- `PrototypeTask` — prototype-объект.
- `PrototypeTaskManager` — singleton, запрашивающий prototype по требованию.
- `SingletonWarmupCoordinator` — отдельный пример `SmartInitializingSingleton`.
- `NotificationLoopLifecycle` — пример `SmartLifecycle`.
- `ExpensiveReportEngineFactoryBean` — фабрика дорогого объекта.
- `ExpensiveReportEngine` — объект, созданный фабрикой.
- `ObservedLifecycleAction` — маркер для аспектного перехвата.
- `LifecycleObservationAspect` — аспект для демонстрации AOP-прокси.
- `ProxiedReportService` — target-объект, который оборачивается в прокси.
- `RequestScopedNotificationContext` — бин области `request`.
- `RequestScopedFacade` — singleton, работающий через scoped proxy.
- `LifecycleDemoController` — HTTP-точка для проверки request scope.
- `ContextRefreshedLogger` — реакция на `ContextRefreshedEvent`.
- `ContextClosedLogger` — реакция на `ContextClosedEvent`.
- `LifecycleCommandLineDemo` — сценарий через `CommandLineRunner`.
- `LifecycleApplicationRunnerDemo` — сценарий через `ApplicationRunner`.
- `CircularDependencyConfig` — отдельный намеренно циклический граф.
- `CircularDependencyShowcase` — безопасный запуск отдельного контекста с циклом.

## Интеграционные тесты

- [SingletonLifecycleOrderTest.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/test/java/org/example/springbeanlifecircle/demo/lifecycle/SingletonLifecycleOrderTest.java:1) — проверяет порядок ключевых lifecycle-хуков у singleton.
- [PrototypeLifecycleTest.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/test/java/org/example/springbeanlifecircle/demo/lifecycle/PrototypeLifecycleTest.java:1) — подтверждает, что prototype автоматически не уничтожается при закрытии контекста.
- [CircularDependencyTest.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/test/java/org/example/springbeanlifecircle/demo/lifecycle/CircularDependencyTest.java:1) — показывает отказ контейнера собирать циклическую зависимость.
- [RequestScopeLifecycleTest.java](/C:/Users/tschu/IdeaProjects/Learning/SpringBeanLifeCircle/src/test/java/org/example/springbeanlifecircle/demo/lifecycle/web/RequestScopeLifecycleTest.java:1) — показывает, что каждый HTTP-запрос получает свой request-scoped target.

## Что чаще всего спрашивают на собеседовании по lifecycle бина

- Чем `BeanFactoryPostProcessor` отличается от `BeanPostProcessor`?
- В какой момент появляется proxy?
- Что вызывается раньше: `@PostConstruct`, `afterPropertiesSet()` или `initMethod`?
- Почему контейнер не вызывает destroy для prototype?
- Что именно делает `@Lazy`?
- Чем `@DependsOn` отличается от обычной зависимости в конструкторе?
- Какие lifecycle-хуки относятся к target-объекту, а какие видны уже на уровне proxy?
- Почему constructor-based circular dependency ломается?
- Когда нужен `FactoryBean`, а когда достаточно `@Bean`?
- Когда использовать `SmartLifecycle`, а когда хватает `@PostConstruct/@PreDestroy`?

## Таблица механизмов

| Механизм | Когда вызывается | Для чего нужен | Когда лучше применять | Когда лучше избегать |
|---|---|---|---|---|
| `@Component` | На этапе регистрации описания бина через сканирование пакетов | Быстро зарегистрировать собственный бин | Для обычных компонентов приложения | Когда нужен тонкий контроль создания через `@Bean` |
| `@Bean` | Во время обработки `@Configuration` | Явно описать создание объекта | Для внешних клиентов, SDK и сторонних классов | Когда достаточно обычного `@Component` |
| `BeanNameAware` | После создания объекта, до init callbacks | Узнать имя бина в контейнере | В инфраструктурном коде | В прикладной бизнес-логике |
| `BeanFactoryAware` | После создания объекта, до init callbacks | Получить доступ к `BeanFactory` | В расширениях и инфраструктуре | В сервисах приложения |
| `ApplicationContextAware` | После создания объекта, до init callbacks | Получить доступ ко всему контексту | В интеграционном коде | Когда хватает обычного внедрения зависимостей |
| `BeanFactoryPostProcessor` | До создания экземпляров бинов | Менять `BeanDefinition` | Для инфраструктурных расширений | Для бизнес-логики |
| `BeanPostProcessor` | До и после инициализации объекта | Дополнить или обернуть бин | Для AOP и инфраструктуры | Для локальных одноразовых задач |
| `DestructionAwareBeanPostProcessor` | Перед уничтожением singleton | Перехватить фазу завершения | Для инфраструктурной очистки | В обычном прикладном коде |
| `@PostConstruct` | После внедрения зависимостей | Локальная инициализация | Проверки, прогрев, короткая подготовка | Для тяжелых долгих операций |
| `InitializingBean` | После `@PostConstruct` | Spring-специфичный init callback | Когда это оправдано в framework-коде | Если хватает `@PostConstruct` |
| `initMethod` | После `afterPropertiesSet()` | Инициализировать внешний класс | Для сторонних библиотек | Для собственных классов без необходимости |
| `SmartInitializingSingleton` | После создания всех singleton | Финальный шаг после полной сборки graph-а singleton-бинов | Для прогрева после старта | Если нужен только локальный init одного бина |
| `@PreDestroy` | При закрытии контекста | Освободить ресурсы | Для клиентов, потоков, соединений | Для prototype без явного владельца |
| `DisposableBean` | После `@PreDestroy` | Spring-специфичный destroy callback | В инфраструктурном коде | Если хватает `@PreDestroy` |
| `destroyMethod` | После `DisposableBean.destroy()` | Закрыть внешний объект | Для сторонних библиотек | Для собственных классов без причины |
| `FactoryBean` | Когда контейнер запрашивает продукт фабрики | Сложное создание объекта | В инфраструктуре и интеграциях | Для обычных сервисов |
| `@Lazy` | Откладывает создание до первого использования | Уменьшить eager-startup | Для редких или тяжелых зависимостей | Чтобы скрывать архитектурные проблемы |
| `@DependsOn` | При формировании порядка инициализации | Явно задать порядок старта | Для bootstrap-компонентов | Вместо нормального DI |
| `singleton` | Один объект на весь контекст | Основной режим работы бинов | Почти всегда по умолчанию | Для данных конкретного запроса |
| `prototype` | Новый объект на каждый запрос к контейнеру | Короткоживущие экземпляры | Для задач, builder-ов, одноразовых объектов | Для тяжелых ресурсов без ручной очистки |
| `request scope` | Один объект на HTTP-запрос | Хранить данные конкретного запроса | В веб-слое | Вне HTTP-сценария |
| `scoped proxy` | При внедрении короткоживущего бина в singleton | Разрешить зависимость с более коротким scope | Для request/session бинов внутри singleton | Когда можно обойтись явной передачей данных |
| `AOP proxy` | Обычно после основной инициализации | Добавить сквозное поведение | Для транзакций, метрик, аудита | Для логики, которую проще написать напрямую |
| `SmartLifecycle` | После refresh и при close | Управлять фазами запуска и остановки | Для фоновых компонентов | Если хватает `@PostConstruct/@PreDestroy` |
| `ApplicationListener<ContextRefreshedEvent>` | После `refresh()` | Узнать, что контекст полностью готов | Для наблюдения и сигналов готовности | Для обычной локальной инициализации |
| `ApplicationListener<ContextClosedEvent>` | При закрытии контекста | Отследить завершение контейнера | Для уведомлений и наблюдения | Для прямой очистки ресурса конкретного бина |
