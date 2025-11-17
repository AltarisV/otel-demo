# === Build Stage ===
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline

COPY src ./src
RUN mvn -q -DskipTests package

# === Runtime Stage ===
FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=build /build/target/otel-backend-0.0.1.jar app.jar

COPY otel/opentelemetry-javaagent.jar opentelemetry-javaagent.jar

EXPOSE 8080

ENTRYPOINT ["java", "-javaagent:/app/opentelemetry-javaagent.jar", "-jar", "/app/app.jar"]
