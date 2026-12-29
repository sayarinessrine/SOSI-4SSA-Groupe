# ---------- Étape 1 : build avec Maven ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q clean package -DskipTests

# ---------- Étape 2 : image d'exécution légère ----------
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/aide-don-service-1.0.0.jar app.jar
EXPOSE 8084
# "healthy" dans docker compose ps quand le service et sa base répondent
HEALTHCHECK --interval=15s --timeout=5s --start-period=90s --retries=5 \
  CMD wget -q -O /dev/null http://127.0.0.1:8084/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
