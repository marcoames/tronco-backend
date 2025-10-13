# Build stage
FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
# Copy pom.xml first for better Docker layer caching
COPY pom.xml .
RUN mvn dependency:go-offline -B
# Copy source and build
COPY src ./src
RUN mvn clean package -DskipTests
# Runtime stage
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
# Create uploads directory for images
RUN mkdir -p /app/uploads/images
# Copy the built jar
COPY --from=build /app/target/*.jar /app/app.jar
# Expose port
EXPOSE 8080
# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:${PORT:-8080}/actuator/health || exit 1
# Run with optimized JVM settings for containers
ENTRYPOINT ["sh", "-c", "java -XX:MaxRAMPercentage=75.0 -XX:+UseContainerSupport -Dserver.port=${PORT:-8080} -jar /app/app.jar"]