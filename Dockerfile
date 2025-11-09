FROM eclipse-temurin:21-jdk-jammy

WORKDIR /app

COPY target/travel-agency-loging-service-1.0-SNAPSHOT.jar app.jar
EXPOSE 8083

ENTRYPOINT ["java", "-jar", "-Dspring.config.location=file:/config/application.properties", "app.jar"]