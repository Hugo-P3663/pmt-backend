# Build Maven JDK 21
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Image d’exécution JRE 21
FROM eclipse-temurin:21-jre
WORKDIR /app

# Variables par défaut à surcharger lors du démarrage du conteneur
ENV SPRING_PROFILES_ACTIVE=local \
    SERVER_PORT=8081 \
    SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/pmt \
    SPRING_DATASOURCE_USERNAME=postgres \
    SPRING_DATASOURCE_PASSWORD=az \
    APP_MAIL_FROM=example@mail.com \
    SPRING_MAIL_APP_USERNAME=example@mail.com \
    SPRING_MAIL_APP_PASSWORD=changeme \
    APP_FRONT_BASE_URL=http://localhost:4200

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8081
ENTRYPOINT ["java","-jar","/app/app.jar"]