# syntax=docker/dockerfile:1

# ---------- Etapa 1: build (Maven + JDK 17, igual que <java.version> del pom.xml) ----------
FROM maven:3.9.12-eclipse-temurin-17 AS build
WORKDIR /app

# Primero solo el pom: la capa de dependencias se reutiliza mientras el pom no cambie
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ---------- Etapa 2: runtime (solo JRE) ----------
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Usuario sin privilegios
RUN addgroup -S spring && adduser -S spring -G spring

COPY --from=build --chown=spring:spring /app/target/*.jar app.jar

USER spring

# La JVM lee JAVA_TOOL_OPTIONS automaticamente; ajusta el heap al limite de memoria del contenedor
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75.0 -XX:+ExitOnOutOfMemoryError"

# Puerto por defecto; la plataforma puede sobrescribirlo con la variable PORT
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
