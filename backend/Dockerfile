# Multi-stage production build for Spring Boot Wedding Gift Backend
# Memory-tuned by default for 512 MB cloud free tiers (Render / Koyeb)
FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder
WORKDIR /app

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN apk add --no-cache curl tzdata \
    && addgroup -S wedding \
    && adduser -S wedding -G wedding

COPY --from=builder /app/target/wedding-gift-backend-*.jar /app/app.jar

ENV JAVA_OPTS="-Djava.net.preferIPv4Stack=true -XX:+UseSerialGC -Xms64m -Xmx280m -XX:MaxMetaspaceSize=128m"

USER wedding

EXPOSE 10000

HEALTHCHECK --interval=15s --timeout=5s --start-period=30s --retries=5 \
  CMD sh -c 'curl -fsS "http://127.0.0.1:${PORT:-${SERVER_PORT:-8080}}/api/health" || exit 1'

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
