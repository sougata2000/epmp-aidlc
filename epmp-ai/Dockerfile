
# syntax=docker/dockerfile:1

# ==========================================
# Stage 1: Build
# ==========================================
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /build/epmp_gen_ai/epmp-ai

# Download dependencies separately for caching
COPY --from=epmp-parent /pom.xml /build/epmp-parent/pom.xml
COPY pom.xml .

RUN mvn -B dependency:go-offline

# Copy application source
COPY src ./src

# Build Spring Boot application
RUN mvn -B clean package -DskipTests


# ==========================================
# Stage 2: Runtime
# ==========================================
FROM eclipse-temurin:21-jre-noble AS runtime

WORKDIR /app

# Create non-root application user
RUN groupadd --gid 10001 epmp \
    && useradd --uid 10001 \
       --gid epmp \
       --no-create-home \
       --shell /usr/sbin/nologin epmp

# Copy executable Spring Boot JAR
COPY --from=builder --chown=10001:10001 \
    /build/epmp_gen_ai/epmp-ai/target/*.jar /app/application.jar

# Run as non-root user
USER 10001:10001

EXPOSE 8080

# JVM container configuration
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75.0 -XX:+ExitOnOutOfMemoryError"

ENTRYPOINT ["java", "-jar", "/app/application.jar"]
