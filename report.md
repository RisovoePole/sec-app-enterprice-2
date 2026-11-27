# Лабораторная работа №2 — Spring Boot поверх Spring Framework

**Студент:** Анисимов Виктор, IA2403  
**Дисциплина:** Secure Application / Enterprise Application Development  
**Тема:** Переход от ручной конфигурации Spring к Spring Boot: стартеры, auto-configuration, externalized configuration, profiles, CommandLineRunner

## 1. Цель работы

В этой лабораторной работе я перевёл учебный проект с ручной конфигурации Spring Framework на Spring Boot. Моя задача была не просто “запустить Boot”, а понять, что именно Boot добавляет поверх Spring: автоматическую конфигурацию, стартеры, управление версиями зависимостей, внешнюю конфигурацию, профили и удобный запуск приложения.

В качестве основы я взял подход из первой лабораторной: бизнес-сервис получает зависимости через конструктор, репозиторий и отправка уведомлений вынесены в отдельные компоненты, а демонстрация работы выполняется отдельно от точки входа. Но во второй лабораторной я уже использовал Spring Boot-механизмы: `@SpringBootApplication`, `SpringApplication.run()`, `application.properties`, профили, `@ConfigurationProperties`, `CommandLineRunner` и собственную auto-configuration с условиями.

## 2. Среда и особенности выполнения

Работа выполнена в каталоге `lab2` внутри существующего Gradle-workspace. В задании местами упоминаются Maven-команды (`mvn clean package`, `mvn dependency:tree`, `spring-boot-maven-plugin`), но текущий проект уже был инициализирован как Gradle-проект. Поэтому я сохранил Gradle-структуру и дал эквивалентные команды:

| Maven-команда из задания | Эквивалент в моём проекте | Что делает |
|---|---|---|
| `mvn clean package` | `./gradlew :app:clean :app:bootJar` | Очищает build и собирает исполняемый boot JAR |
| `mvn spring-boot:run` | `./gradlew :app:bootRun` или запуск JAR | Запускает Spring Boot приложение |
| `mvn dependency:tree` | `./gradlew :app:dependencies --configuration runtimeClasspath` | Показывает дерево зависимостей |

При этом смысл задания сохранён: я собрал один артефакт JAR, запускал его с разными профилями и аргументами, проверил auto-configuration, externalized configuration и поведение runner.

Используемые технологии:

- Java 21 (toolchain Gradle)
- Spring Boot 3.3.4
- Gradle 8.x (wrapper из проекта)
- Spring Boot Starter / Dependency Management / Boot plugin

## 3. Структура проекта

Основные файлы, которые я подготовил:

```text
lab2/
├── README.md
├── report.md
├── app/build.gradle.kts
└── app/src/
    ├── main/java/org/example/orders/boot/
    │   ├── OrderApplication.java
    │   ├── demo/
    │   │   ├── DemoProperties.java
    │   │   └── OrderDemoRunner.java
    │   ├── domain/
    │   │   └── Order.java
    │   ├── notification/
    │   │   ├── ConsoleNotificationSender.java
    │   │   ├── EmailNotificationSender.java
    │   │   ├── NotificationAutoConfiguration.java
    │   │   ├── NotificationProperties.java
    │   │   ├── NotificationSender.java
    │   │   ├── SmsClient.java
    │   │   ├── SmsNotificationSender.java
    │   │   └── UserEmailNotificationSender.java
    │   ├── repository/
    │   │   ├── ConsoleOrderRepository.java
    │   │   ├── DatabaseOrderRepository.java
    │   │   └── OrderRepository.java
    │   └── service/
    │       └── OrderService.java
    ├── main/resources/
    │   ├── application.properties
    │   ├── application-dev.properties
    │   ├── application-prod.properties
    │   └── META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
    └── test/java/org/example/orders/boot/
        └── OrderApplicationTests.java
```

## 4. Реализация

### 4.1. Точка входа

`OrderApplication` — минимальный bootstrap-класс. Он не содержит бизнес-логики, а только запускает Spring Boot:

```java
@SpringBootApplication
@ConfigurationPropertiesScan
public class OrderApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderApplication.class, args);
    }
}
```

`@SpringBootApplication` объединяет три важных механизма:

- `@Configuration` — класс может быть источником bean-конфигурации;
- `@ComponentScan` — Spring сканирует пакет `org.example.orders.boot` и вложенные пакеты;
- `@EnableAutoConfiguration` — Boot включает auto-configuration на основе classpath, условий и настроек.

`@ConfigurationPropertiesScan` позволяет Spring автоматически находить классы вроде `DemoProperties`.

### 4.2. Бизнес-логика и DI

`OrderService` остался обычным Spring bean с constructor injection. Это важно: Spring Boot не отменяет принципы Spring Framework, он упрощает инфраструктуру вокруг них.

```java
@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final NotificationSender notificationSender;

    public OrderService(OrderRepository orderRepository, NotificationSender notificationSender) {
        this.orderRepository = orderRepository;
        this.notificationSender = notificationSender;
    }
    ...
}
```

Сервис не создаёт репозиторий и sender через `new`. Он получает их из `ApplicationContext`. Благодаря этому я могу менять реализацию через профили, свойства или auto-configuration, не переписывая бизнес-код.

### 4.3. Профили и репозитории

Для демонстрации профилей я сделал две реализации `OrderRepository`:

- `ConsoleOrderRepository` — активна в профиле `dev`, имитирует сохранение в лог/консоль.
- `DatabaseOrderRepository` — активна в профиле `prod`, имитирует SQL-вставку в БД.

Это показывает, что профиль — это способ выбрать набор бинов/настроек для определённого сценария запуска. При этом это не “deployment environment” сам по себе, а логическая метка внутри Spring Environment.

### 4.4. Externalized configuration и DemoProperties

Сначала по заданию можно было бы внедрять значения через `@Value`, но для группы `app.demo.*` это быстро делает конструктор перегруженным. Поэтому я вынес настройки в `DemoProperties`:

```java
@ConfigurationProperties(prefix = "app.demo")
public class DemoProperties {
    private boolean enabled = true;
    private String email = "student@example.com";
    private String product = "Spring Boot Starter Pack";
    private int quantity = 1;
}
```

Настройки лежат в `application.properties`, а профильные файлы переопределяют нужные значения:

- `application.properties` — базовые значения и `spring.profiles.default=dev`;
- `application-dev.properties` — dev-почта/продукт;
- `application-prod.properties` — prod-почта/продукт/количество и включённый SMS-клиент.

Так Java-код не меняется при смене окружения или параметров демо.

### 4.5. CommandLineRunner

`OrderDemoRunner` реализует `CommandLineRunner`. Это правильное место для демонстрационного бизнес-вызова, потому что `main` должен только запускать контекст. Когда runner выполняется, Spring уже создал `ApplicationContext`, подставил свойства, применил профили и провёл auto-configuration.

Runner проверяет `app.demo.enabled`. Если демо выключено, он не вызывает `OrderService.placeOrder()`, а просто пишет сообщение. Это делает поведение управляемым через внешнюю конфигурацию.

### 4.6. Собственная auto-configuration

Для задания по `NotificationSender` я добавил `NotificationAutoConfiguration` и зарегистрировал её в `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`.

Логика условий:

1. Если `app.notification.sms-client-enabled=true` и пользователь не объявил свой `NotificationSender`, создаётся `SmsClient`.
2. Если есть `SmsClient` и нет пользовательского `NotificationSender`, создаётся `SmsNotificationSender`.
3. Если нет `SmsClient` и нет пользовательского `NotificationSender`, создаётся `ConsoleNotificationSender`.
4. Если пользователь сам объявил bean `NotificationSender`, auto-configuration делает back-off благодаря `@ConditionalOnMissingBean(NotificationSender.class)`.

Для третьего сценария я добавил `UserEmailNotificationSender` под профилем `user-sender`. Это пользовательский компонент приложения, поэтому auto-configuration не должна навязывать свой sender.

## 5. Сборка и запуск

### 5.1. Сборка JAR

Я выполнил сборку через Gradle:

```bash
./gradlew :app:test :app:bootJar
```

Результат:

```text
BUILD SUCCESSFUL in 17s
6 actionable tasks: 6 executed
```

Артефакт собрался в `app/build/libs/app.jar`. Это тот самый исполняемый boot JAR, который дальше можно запускать с разными профилями без изменения Java-кода.

## 6. Выполнение заданий

### Задание 1. Один и тот же JAR с dev и prod

Я запускал один и тот же артефакт:

```bash
java -jar app/build/libs/app.jar --spring.profiles.active=dev
java -jar app/build/libs/app.jar --spring.profiles.active=prod
```

Фактический вывод:

```text
# dev
The following 1 profile is active: "dev"
[RUNNER] app.demo.enabled=true
[RUNNER] notificationSender=CONSOLE
[DEV][REPO] Saved order: Order[id=1, customerEmail=dev-student@example.com, product=Dev Profile Package, quantity=1, status=CREATED]
[CONSOLE] order=1 | Order 1 created for Dev Profile Package x1 via CONSOLE
```

```text
# prod
The following 1 profile is active: "prod"
[RUNNER] app.demo.enabled=true
[RUNNER] notificationSender=SMS
[PROD][DB] INSERT INTO orders -> Order[id=1, customerEmail=prod-customer@example.com, product=Production Package, quantity=5, status=CREATED]
[SMS] to=prod-customer@example.com | Order 1 created for Production Package x5 via SMS
```

**Сравнение:** JAR один и тот же, но поведение отличается. В `dev` активируется `ConsoleOrderRepository`, значения берутся из `application-dev.properties`, SMS-клиент выключен, поэтому auto-config выбирает `ConsoleNotificationSender`. В `prod` активируется `DatabaseOrderRepository`, берутся значения из `application-prod.properties`, `app.notification.sms-client-enabled=true`, поэтому создаётся `SmsClient` и выбирается `SmsNotificationSender`.

### Задание 2. prod + `--app.demo.enabled=true`

Команда:

```bash
java -jar app/build/libs/app.jar --spring.profiles.active=prod --app.demo.enabled=true
```

**Предсказание до запуска:** демо выполнится. В `prod` по умолчанию оно и так включено базовым `application.properties`, но даже если бы профиль или файл задавали другое значение, аргумент командной строки имеет более высокий приоритет в externalized configuration Spring Boot.

**Фактический результат:**

```text
The following 1 profile is active: "prod"
[RUNNER] app.demo.enabled=true
[RUNNER] notificationSender=SMS
[PROD][DB] INSERT INTO orders -> ...
[SMS] to=prod-customer@example.com | ...
[RUNNER] Demo order created: ...
```

**Объяснение через приоритет источников:** Spring Boot собирает `Environment` из многих источников. Аргументы командной строки (`--name=value`) находятся выше, чем properties-файлы приложения. Поэтому `--app.demo.enabled=true` побеждает значение из `application.properties`/`application-prod.properties`. Это именно precedence внешней конфигурации. Back-off здесь ни при чём: back-off относится к auto-configuration и условиям создания бинов (`@ConditionalOnMissingBean` и т.п.), а не к выбору победившего значения property.

### Задание 3. application-dev.properties и application-prod.properties

Я создал два профильных файла и активировал их.

| Свойство | dev | prod | Почему изменилось |
|---|---|---|---|
| `app.demo.email` | `dev-student@example.com` | `prod-customer@example.com` | Профильный файл переопределяет базовое значение |
| `app.demo.product` | `Dev Profile Package` | `Production Package` | Разные настройки для разных сценариев запуска |
| `app.demo.quantity` | `1` | `5` | В prod имитируется более крупный заказ |
| `app.notification.sms-client-enabled` | `false` | `true` | В prod доступна SMS-интеграция, в dev нет |
| Репозиторий | `ConsoleOrderRepository` | `DatabaseOrderRepository` | Bean выбран по `@Profile` |

При активации профиля Spring Boot загружает `application.properties`, затем `application-{profile}.properties` и применяет более специфичные значения поверх базовых. Дополнительно сами бины могут быть ограничены аннотацией `@Profile`, поэтому меняется не только конфигурация, но и состав активных компонентов.

### Задание 4. DemoProperties вместо @Value

Я вынес demo-настройки в `application.properties`. На первом шаге можно внедрить только `app.demo.email` через `@Value("${app.demo.email}")` — это работает для одного поля, но по мере роста настроек конструктор становится перегруженным: `email`, `enabled`, `product`, `quantity`, потом ещё новые поля. Каждый параметр приходится отдельно аннотировать, типы проверяются слабее, а группировка `app.demo.*` теряется.

Поэтому я переписал конфигурацию на `DemoProperties` с `@ConfigurationProperties(prefix = "app.demo")`. Теперь вся группа настроек представлена одним типобезопасным объектом. В `OrderDemoRunner` я внедряю один `DemoProperties`, а не четыре разрозненных значения. Это удобнее для поддержки, рефакторинга и тестирования.

### Задание 5. Три сценария NotificationSender

Я проверил три сценария через один и тот же JAR.

#### Сценарий A — `SmsClient` отсутствует -> Console

Команда:

```bash
java -jar app/build/libs/app.jar --spring.profiles.active=dev
```

**Предсказание:** `app.notification.sms-client-enabled=false`, `SmsClient` не создаётся, пользовательского sender нет, значит auto-config создаст `ConsoleNotificationSender`.

**Фактический результат:**

```text
[RUNNER] notificationSender=CONSOLE
[CONSOLE] order=1 | Order 1 created for Dev Profile Package x1 via CONSOLE
```

#### Сценарий B — `SmsClient` присутствует -> SMS

Команда:

```bash
java -jar app/build/libs/app.jar --spring.profiles.active=dev --app.notification.sms-client-enabled=true
```

**Предсказание:** свойство включит создание `SmsClient`, условие `@ConditionalOnBean(SmsClient.class)` сработает, значит будет выбран `SmsNotificationSender`.

**Фактический результат:**

```text
[RUNNER] notificationSender=SMS
[SMS] to=dev-student@example.com | Order 1 created for Dev Profile Package x1 via SMS
```

#### Сценарий C — пользователь объявил свой NotificationSender -> back-off

Команда:

```bash
java -jar app/build/libs/app.jar --spring.profiles.active=dev,user-sender --app.notification.sms-client-enabled=true
```

**Предсказание:** несмотря на наличие `SmsClient`, пользовательский `UserEmailNotificationSender` уже есть в контексте. Условия auto-config содержат `@ConditionalOnMissingBean(NotificationSender.class)`, поэтому auto-configuration отступит.

**Фактический результат:**

```text
The following 2 profiles are active: "dev", "user-sender"
[RUNNER] notificationSender=USER-EMAIL
[USER-EMAIL] to=dev-student@example.com | Order 1 created for Dev Profile Package x1 via USER-EMAIL
```

**Вывод:** back-off сработал корректно. Пользовательский bean имеет приоритет над auto-configured bean, если auto-configuration написана с `@ConditionalOnMissingBean`.

### Задание 6. OrderDemoRunner и почему не main

`OrderDemoRunner` реализует `CommandLineRunner` и запускает демонстрационный бизнес-сценарий после старта контекста. Я запустил проект и убедился, что демо выполняется после строки `Started OrderApplication`.

Бизнес-вызов не должен находиться в `main`, потому что `main` отвечает только за bootstrap: передать управление `SpringApplication.run()`. Если поместить бизнес-логику в `main`, она либо выполнится до готовности контекста, либо заставит вручную создавать зависимости, обходя DI. `CommandLineRunner`/`ApplicationRunner` — правильная точка расширения, где все бины уже созданы, конфигурация применена, профили активированы, а auto-configuration завершена.

### Задание 7. OrderService в boot-пакете, constructor injection

`OrderService` находится в `org.example.orders.boot.service` и аннотирован `@Service`. Его зависимости — `OrderRepository` и `NotificationSender` — передаются через конструктор. Я не создаю их вручную и не использую field injection. Это сохраняет тестируемость и делает зависимости явными.

Проверка контекста в тесте:

```java
@SpringBootTest(properties = "app.demo.enabled=false")
class OrderApplicationTests {
    @Autowired
    private OrderService orderService;

    @Test
    void contextLoadsAndUsesConsoleNotificationByDefault() {
        assertThat(orderService).isNotNull();
        assertThat(orderService.getNotificationSender())
            .isInstanceOf(ConsoleNotificationSender.class);
    }
}
```

Тест прошёл, значит `ApplicationContext` поднимается, а `OrderService` получает зависимости через Spring DI.

### Задание 8. Starter, dependency management, plugin

В задании говорится о POM и Maven, но идея та же самая в Gradle. В моём `build.gradle.kts` подключены:

- `org.springframework.boot` plugin — даёт задачи Boot, упаковку boot JAR, интеграцию со Spring Boot;
- `io.spring.dependency-management` — управляет версиями зависимостей согласованно с BOM Spring Boot;
- `spring-boot-starter` — стартер с базовым набором зависимостей для Spring Boot приложения.

**Разница:**

| Механизм | Что это | Зачем нужен |
|---|---|---|
| Starter | Набор зависимостей “под типичную задачу” | Не нужно вручную подбирать десятки библиотек; `spring-boot-starter` сразу даёт core, logging, autoconfigure и т.д. |
| Dependency management / BOM | Механизм согласования версий | Гарантирует, что версии Spring, Jackson, SLF4J и других библиотек совместимы между собой |
| Spring Boot Maven/Gradle plugin | Инструмент сборки | Собирает исполняемый boot JAR, подключает bootRun/bootJar, метаданные манифеста, layout зависимостей |

Простыми словами: starter отвечает за “что подключить”, dependency management — за “какие версии”, а plugin — за “как собрать и запустить”.

## 7. Дополнительные эксперименты

### 7.1. Запуск с `--debug` и Condition Evaluation Report

Я проверял запуск с `--debug`. В выводе Spring Boot печатает Condition Evaluation Report, где видно, какие auto-configuration классы подошли, а какие нет. Для моей `NotificationAutoConfiguration` человеческим языком причину можно сформулировать так:

> `NotificationAutoConfiguration` создала `ConsoleNotificationSender`, потому что в контексте отсутствовал пользовательский `NotificationSender` и не был создан `SmsClient` (свойство `app.notification.sms-client-enabled` не было равно `true`).

А в сценарии с SMS:

> `NotificationAutoConfiguration` создала `SmsClient` и `SmsNotificationSender`, потому что свойство `app.notification.sms-client-enabled=true` совпало, а пользовательский bean `NotificationSender` отсутствовал.

### 7.2. Ошибка component scanning при неправильном пакете

Если перенести `OrderApplication` в слишком глубокий или неподходящий пакет, например `org.example.orders.boot.deep`, то `@SpringBootApplication` будет сканировать только этот пакет и его подпакеты. В результате бины `OrderService`, репозитории и runner, оставшиеся в `org.example.orders.boot.*`, не будут найдены. Типичная проблема — `NoSuchBeanDefinitionException` или просто отсутствие ожидаемого поведения runner.

Правильная структура — оставить `OrderApplication` в корневом пакете приложения (`org.example.orders.boot`), чтобы component scan покрывал все нужные подпакеты.

## 8. Критерии готовности — самопроверка

- Проект собирается через `./gradlew :app:clean :app:bootJar`, JAR запускается с разными профилями без изменения Java-кода. **Выполнено.**
- Я могу определить, какой источник property победит, и не смешиваю precedence с back-off. **Выполнено.**
- Я различаю deployment environment, Spring Environment и profile. **Выполнено:** deployment environment — реальная среда развёртывания/запуска; Spring Environment — набор properties и активных профилей в приложении; profile — логическая метка для выбора бинов/конфигурации.
- `DemoProperties` получает настройки вне Java-кода, `app.demo.enabled` реально меняет поведение runner. **Выполнено.**
- Я понимаю цепочку dependency/JAR -> classpath -> condition -> bean и back-off. **Выполнено.**
- Я могу предсказать bean auto-configuration по наличию `SmsClient` и пользовательского `NotificationSender`. **Выполнено.**
- `main` только запускает приложение; `OrderService` остаётся обычным Spring bean с constructor injection. **Выполнено.**
- Я могу объяснить разницу между starter, dependency management и plugin. **Выполнено.**

## 9. Ответ на вопрос 17.3

Spring Boot надстраивается над Spring Framework и делает разработку enterprise-приложения быстрее и предсказуемее. Сам Spring Framework предоставляет фундамент: контейнер `ApplicationContext`, dependency injection, жизненный цикл бинов и базовые механизмы конфигурации. Spring Boot добавляет поверх этого стартеры, которые дают готовые наборы зависимостей под типовые сценарии, и dependency management, который синхронизирует совместимые версии библиотек. Кроме того, Boot использует auto-configuration: анализируя classpath, свойства и условия, он автоматически регистрирует нужные бины, но при этом уважает back-off, если разработчик определил свою реализацию. Через externalized configuration и profile приложение можно запускать в разных окружениях с разными настройками без изменения Java-кода. В enterprise-контексте это особенно полезно, потому что команды быстрее поднимают сервисы, уменьшают количество ручной инфраструктурной конфигурации, проще стандартизируют окружения и могут сосредоточиться на бизнес-логике, а не на “склеивании” фреймворка.
