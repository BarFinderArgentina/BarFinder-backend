# ─────────────────────────────────────────────────────────────────────────────
# Dockerfile de producción — usado por Render
# Multi-stage: Stage 1 compila con Maven, Stage 2 ejecuta solo el JAR
# ─────────────────────────────────────────────────────────────────────────────

# ── Stage 1: Build ───────────────────────────────────────────────────────────
FROM maven:3.9.6-eclipse-temurin-17 AS builder

WORKDIR /app

# Copiar pom.xml primero para aprovechar el cache de capas de Docker
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Copiar el resto del código fuente y compilar
COPY src ./src
RUN mvn clean package -DskipTests -q

# ── Stage 2: Runtime ─────────────────────────────────────────────────────────
# Usamos Debian (jammy) en lugar de Alpine: mejor compatibilidad SSL con Java
# y los certificados CA del sistema están disponibles para el driver PostgreSQL
FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

# Copiar solo el JAR generado desde el stage de build
COPY --from=builder /app/target/barfinder-1.0.0.jar app.jar

# Puerto en el que Spring Boot escucha
EXPOSE 8080

# Activar perfil de producción (Supabase como DB)
ENV SPRING_PROFILES_ACTIVE=prod

ENTRYPOINT ["java", "-Djava.net.preferIPv4Stack=true", "-jar", "app.jar"]
