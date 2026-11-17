
# По умолчанию выполняем запуск
default: run

# Сборка и прогон тестов
build:
    ./gradlew build

# Запуск тестов
test:
    ./gradlew test --rerun-tasks
# Запуск приложения
run:
    ./gradlew run

# Быстрый запуск без повторной очистки (для повседневной разработки)
start:
    ./gradlew run --quiet

# Полная очистка и пересборка "с нуля"
rebuild:
    ./gradlew clean build

# Удаление скомпилированных файлов
clean:
    ./gradlew clean
#
# Дерево зависимостей компиляции (основной код)
deps-compile:
    ./gradlew :app:dependencies --configuration compileClasspath

# Дерево зависимостей выполнения (то, что реально попадает в рантайм)
deps-runtime:
    ./gradlew :app:dependencies --configuration runtimeClasspath

# Дерево тестовых зависимостей (JUnit, Spring Boot Test и т.д.)
deps-test:
    ./gradlew :app:dependencies --configuration testCompileClasspath

# Поиск конкретной библиотеки (использование: just deps-find spring-context)
deps-find target:
    ./gradlew :app:dependencyInsight --dependency {{ target }} --configuration compileClasspath
