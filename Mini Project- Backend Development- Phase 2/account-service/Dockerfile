FROM eclipse-temurin:17-jdk-alpine

# Copy the jar file (any jar present in target/)
COPY target/*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "/app.jar"]
