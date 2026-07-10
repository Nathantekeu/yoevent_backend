# ── Build stage ───────────────────────────────────────────────────────────────
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Download dependencies first — this layer is cached as long as pom.xml doesn't change
COPY pom.xml .
RUN mvn dependency:go-offline -B -q

# Now copy source and build — only this layer reruns on code changes
COPY lombok.config .
COPY src ./src
RUN mvn package -DskipTests -o -q

# ── Runtime stage ─────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
