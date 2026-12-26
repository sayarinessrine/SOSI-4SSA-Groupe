# Dockerfile generique Spring Boot (Maven). A copier a la racine de chaque service.
# Java 21 par defaut ; pour un projet Java 17 : docker build --build-arg JAVA_VERSION=17 ...
ARG JAVA_VERSION=21
FROM maven:3.9-eclipse-temurin-${JAVA_VERSION} AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q clean package -DskipTests

ARG JAVA_VERSION=21
FROM eclipse-temurin:${JAVA_VERSION}-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
