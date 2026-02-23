# syntax=docker/dockerfile:1
#
# Multi-stage Spring Boot build.
# Stage 1 (builder): download dependencies then compile with Maven wrapper.
# Stage 2 (runtime): minimal JRE image with only the fat JAR.

# ── Stage 1: build ────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app

# Copy Maven wrapper files first - cached unless Maven version changes
COPY mvnw ./
COPY .mvn .mvn

# Ensure mvnw is executable
RUN chmod +x mvnw

# Copy POM file for dependency resolution - cached unless pom.xml changes
COPY pom.xml ./

# Download dependencies only - cached unless pom.xml changes
RUN ./mvnw dependency:go-offline -B --no-transfer-progress

# Copy application source
COPY src ./src

# Build fat JAR, skip tests for speed
RUN ./mvnw package -DskipTests -B --no-transfer-progress

# ── Stage 2: runtime ──────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine AS runtime

WORKDIR /app

# Copy only the built JAR from the builder stage
COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
    CMD wget -qO- http://localhost:8080/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
