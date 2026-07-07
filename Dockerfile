# 1. БАЗОВЫЙ ОБРАЗ (FROM)
# Используем Eclipse Temurin (OpenJDK) версии 25.
# "jdk-alpine" - это самая легкая версия (на базе Alpine Linux, весит очень мало).
# Если alpine не сработает, можешь заменить на "jdk-jammy" (на базе Ubuntu, но тяжелее).
FROM eclipse-temurin:25-jdk-alpine

# РАБОЧАЯ ДИРЕКТОРИЯ (WORKDIR)
WORKDIR /app

# Копируем папку с локальными библиотеками
COPY libs /app/libs

# Копируем сам JAR файл приложения
COPY build/libs/example-*.jar app.jar

# КОМАНДА ЗАПУСКА (ENTRYPOINT)
ENTRYPOINT ["java", "-jar", "app.jar"]