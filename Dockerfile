# Image d'execution Java 23 ; le jar est compile avant (mvn package)
FROM eclipse-temurin:23-jre
WORKDIR /app
COPY target/*.jar app.jar
ENV SPRING_PROFILES_ACTIVE=docker
# 8080 : SSR ; 8081 : REST/CSR (la meme image sert aux deux conteneurs)
EXPOSE 8080 8081
ENTRYPOINT ["java", "-jar", "app.jar"]