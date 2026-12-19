# Image d'execution Java 23 ; le jar est compile avant (mvn package)
FROM eclipse-temurin:23-jre
WORKDIR /app
COPY target/*.jar app.jar
ENV SPRING_PROFILES_ACTIVE=docker
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]