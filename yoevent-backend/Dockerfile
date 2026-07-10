# ── Build stage ──────────────────────────────────────────────────────────────
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy parent pom first (for dependency caching)
COPY pom.xml ./pom.xml

# Copy shared libraries that yoevent-backend depends on
COPY yoevent-common ./yoevent-common
COPY yoevent-events ./yoevent-events

# Copy the monolith module
COPY yoevent-backend ./yoevent-backend

# Build only the required modules (skips api-gateway, individual services, etc.)
RUN mvn -pl yoevent-common,yoevent-events,yoevent-backend -am package -DskipTests

# ── Runtime stage ─────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/yoevent-backend/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]
