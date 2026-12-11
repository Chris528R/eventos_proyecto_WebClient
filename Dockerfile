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

# Flags de la JVM (se leen automaticamente). Pensadas para contenedores con poca CPU:
#  - MaxRAMPercentage: ajusta el heap al limite de memoria del contenedor
#  - TieredStopAtLevel=1 + SerialGC: arranque mucho mas rapido con fraccion de CPU
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75.0 -XX:+ExitOnOutOfMemoryError -XX:TieredStopAtLevel=1 -XX:+UseSerialGC"

# Jar "extraido" (app.jar + lib/): arranca mas rapido que el fat jar
COPY --from=build /app/target/*.jar /tmp/app.jar
RUN java -Djarmode=tools -jar /tmp/app.jar extract --destination /app/extracted \
    && rm /tmp/app.jar

# Class Data Sharing (CDS): una corrida de "entrenamiento" que solo levanta el contexto
# y sale, guardando las clases cargadas en app.jsa. No se conecta a la BD; los valores
# de abajo son ficticios y solo existen durante este RUN (no quedan en la imagen).
WORKDIR /app/extracted
RUN DB_URL=jdbc:postgresql://127.0.0.1:1/cds DB_USERNAME=cds DB_PASSWORD=cds \
    JWT_SECRET=cds-training-only-not-a-real-secret-0123456789 \
    java -XX:ArchiveClassesAtExit=app.jsa -Xlog:cds=off -Xlog:cds+dynamic=off \
         -Dspring.context.exit=onRefresh \
         -Dspring.jpa.hibernate.ddl-auto=none \
         -Dspring.jpa.properties.hibernate.boot.allow_jdbc_metadata_access=false \
         -jar app.jar > /dev/null \
    && test -s app.jsa

USER spring

# Puerto por defecto; la plataforma puede sobrescribirlo con la variable PORT
EXPOSE 8080

# Si app.jsa no fuera compatible, la JVM lo ignora y arranca normal
ENTRYPOINT ["java", "-XX:SharedArchiveFile=app.jsa", "-jar", "app.jar"]