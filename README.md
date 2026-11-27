# Лабораторная работа №2 — Spring Boot

## Что реализовано

- Spring Boot приложение `OrderApplication` (`@SpringBootApplication`, `SpringApplication.run`).
- Бизнес-логика вынесена в `OrderService` с constructor injection.
- Конфигурация вынесена во внешние свойства: `application.properties`, `application-dev.properties`, `application-prod.properties`.
- `DemoProperties` использует `@ConfigurationProperties(prefix = "app.demo")`.
- `OrderDemoRunner` реализует `CommandLineRunner` и запускает демо-сценарий только при `app.demo.enabled=true`.
- Профили `dev` и `prod` переключают репозиторий заказов (`ConsoleOrderRepository` / `DatabaseOrderRepository`).
- Собственная auto-configuration `NotificationAutoConfiguration` выбирает `NotificationSender` по условиям:
  - `SmsClient` отсутствует -> `ConsoleNotificationSender`
  - `SmsClient` присутствует -> `SmsNotificationSender`
  - пользователь объявил свой `NotificationSender` -> auto-configuration отступает (back-off)

## Структура

- `app/src/main/java/org/example/orders/boot/` — основной код
- `app/src/main/resources/` — конфигурация и регистрация auto-configuration
- `report.md` — подробный отчёт по лабораторной работе

## Сборка и запуск

```bash
./gradlew :app:clean :app:bootJar
java -jar app/build/libs/app.jar
```

Запуск с профилями:

```bash
java -jar app/build/libs/app.jar --spring.profiles.active=dev
java -jar app/build/libs/app.jar --spring.profiles.active=prod
java -jar app/build/libs/app.jar --spring.profiles.active=prod --app.demo.enabled=true
```

Проверка dependency tree:

```bash
./gradlew :app:dependencies --configuration runtimeClasspath
```

## Короткие ответы по заданиям

1. `mvn clean package` в Gradle-эквиваленте: `./gradlew clean bootJar`. Один и тот же JAR ведёт себя по-разному в `dev` и `prod`, потому что профиль меняет бин репозитория и значения свойств.
2. При `prod` + `--app.demo.enabled=true` демо всё равно выполнится: аргумент командной строки имеет более высокий приоритет, чем свойства в `application*.properties`. Это precedence внешней конфигурации, а не back-off auto-configuration.
3. `application-dev.properties` и `application-prod.properties` переопределяют `app.demo.*` и `app.notification.sms-client-enabled`. При активации профиля Spring Environment берёт значения из профильного файла поверх базового `application.properties`.
4. `@Value` работает, но разрастается по конструктору. `@ConfigurationProperties` группирует `app.demo.*` в один типобезопасный объект `DemoProperties`.
5. Три сценария NotificationSender:
   - `SmsClient` отсутствует -> создаётся `ConsoleNotificationSender`.
   - `SmsClient` присутствует -> создаётся `SmsNotificationSender`.
   - есть пользовательский `NotificationSender` -> auto-config не создаёт свой sender (back-off через `@ConditionalOnMissingBean`).
6. `OrderDemoRunner` содержит бизнес-вызов, потому что `main` должен только bootstrap-ить Spring Boot. Runner выполняется после поднятия `ApplicationContext`.
7. `OrderService` остался обычным Spring bean с constructor injection; зависимости получает из контекста, а не создаёт вручную.
8. Starter даёт готовый набор зависимостей, dependency management фиксирует согласованные версии, а `spring-boot-maven-plugin`/Boot Gradle plugin собирает исполняемый fat/boot JAR.

Spring Boot надстраивается над Spring Framework и убирает большую часть инфраструктурной рутины. Spring Framework даёт основу — контейнер `ApplicationContext`, DI, lifecycle бинов и механизмы конфигурации, но разработчик сам собирает зависимости, настраивает инфраструктуру и решает, какие бины создавать вручную. Spring Boot добавляет поверх этого стартеры (`starter`) как готовые наборы зависимостей, `dependency management` с согласованными версиями библиотек, auto-configuration, которая по classpath и условиям сама регистрирует нужные бины, а также externalized configuration и profiles для управления поведением приложения вне Java-кода. В enterprise-приложении это особенно полезно, потому что команда быстрее поднимает сервис, одинаково запускает его в разных окружениях, меньше ошибается в совместимости библиотек и может сосредоточиться на бизнес-логике, а не на шаблонной конфигурации.
