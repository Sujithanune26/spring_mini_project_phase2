FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app

COPY target/transaction-service-3.2.2.jar app.jar

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
