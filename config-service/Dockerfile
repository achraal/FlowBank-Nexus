# syntax=docker/dockerfile:1

# Stage 1 : Build Maven avec cache partagé BuildKit + retries
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN --mount=type=cache,id=flowbank-m2,target=/root/.m2 \
    mvn package -DskipTests -B \
    -Dmaven.wagon.http.retryHandler.count=5 \
    -Dhttp.keepAlive=false

# Stage 2 : Image d'exécution légère et sécurisée (non-root)
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S appgroup && adduser -S appuser -G appgroup
COPY --from=build /app/target/*.jar app.jar
RUN chown appuser:appgroup app.jar

USER appuser
ENTRYPOINT ["java", "-jar", "app.jar"]
