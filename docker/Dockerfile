# Stage 1: Build stage using Maven and JDK 21
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app

# Copy Maven descriptor and pre-fetch dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy project source and build package
COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Runtime stage using a minimal JRE
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copy the built JAR from build stage
COPY --from=build /app/target/system-discovery-network-1.0.0.jar app.jar

# Expose server port
EXPOSE 8080

# Configure JVM flags and run the app jar
ENTRYPOINT ["java", "-XX:+UseG1GC", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
