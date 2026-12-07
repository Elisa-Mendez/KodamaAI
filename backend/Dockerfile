# ==============================================================================
# KODAMA AI Backend — Multi-stage Production Dockerfile (Java 21 + Spring Boot 3)
# ==============================================================================

FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder
WORKDIR /build

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests -B

FROM eclipse-temurin:21-jre-alpine AS runtime
WORKDIR /app

RUN addgroup -S kodama && adduser -S kodama -G kodama
COPY --from=builder /build/target/*.jar app.jar
RUN chown -R kodama:kodama /app

USER kodama
EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=40s --retries=3 \
  CMD wget -qO- http://localhost:8080/api/health || exit 1

ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
