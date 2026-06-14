# Build stage (monorepo root context)
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY yoevent-common yoevent-common
COPY yoevent-events yoevent-events
COPY api-gateway api-gateway
COPY auth-service auth-service
COPY event-service event-service
COPY ticketing-service ticketing-service
COPY payment-service payment-service
COPY notification-service notification-service
COPY search-service search-service
RUN --mount=type=cache,target=/root/.m2 mvn -pl auth-service -am package -DskipTests -q

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/auth-service/target/*.jar app.jar
RUN addgroup -S appgroup && adduser -S appuser -G appgroup && chown -R appuser:appgroup /app
USER appuser
ENTRYPOINT ["java", "-jar", "app.jar"]
