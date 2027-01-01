# syntax=docker/dockerfile:1

FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN --mount=type=cache,id=flowbank-m2,target=/root/.m2,sharing=locked \
    mvn package -DskipTests -B \
    -Daether.connector.http.retryHandler.count=5 \
    -Daether.connector.requestTimeout=180000

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Requis par RocksDB JNI (Kafka Streams) sur Alpine
RUN apk add --no-cache libstdc++

RUN addgroup -S appgroup && adduser -S appuser -G appgroup
COPY --from=build /app/target/*.jar app.jar
RUN chown appuser:appgroup app.jar

USER appuser
ENTRYPOINT ["java", "-jar", "app.jar"]
