# Use an official OpenJDK 17 JDK Slim image as a base
FROM --platform=linux/amd64 openjdk:17-jdk-slim

# Set the working directory inside the container
WORKDIR /app

# Copy the Spring Boot JAR file into the Docker container
COPY target/PizzaDronz-1.0-SNAPSHOT.jar /app/PizzaDronz.jar

# Expose port 8080 for the Spring Boot application
EXPOSE 8080

# Run the JAR file
ENTRYPOINT ["java", "-jar", "/app/PizzaDronz.jar"]