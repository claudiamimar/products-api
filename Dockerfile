FROM gradle:8.8-jdk21-alpine AS builder

WORKDIR /app

# Copy source and build the application
COPY build.gradle settings.gradle /app/
COPY src ./src
# Build using standard gradle
RUN gradle clean build -x test --no-daemon

# Final Stage: lightweight JRE image
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Best practice: run as non-root user
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copy built JAR from builder stage
COPY --from=builder /app/build/libs/mango-store-1.0.0.jar app.jar

# JVM flags tailored for constrained container environments (1GB RAM max)
# -XX:MaxRAMPercentage=75.0 allocates 750MB to JVM heap in a 1GB container
# -XX:+UseZGC provides low-latency GC, though G1GC is default and fine too. We stick to standard defaults optimized for containers.
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -XX:+UseG1GC -XshowSettings:vm"

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
