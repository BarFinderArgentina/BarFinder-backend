# ─────────────────────────────────────────────────────────────────────────────
# Dockerfile de producción — usado por Render (y cualquier plataforma de deploy)
# Multi-stage: Stage 1 compila con Maven, Stage 2 ejecuta solo el JAR
# ─────────────────────────────────────────────────────────────────────────────

# ── Stage 1: Build ───────────────────────────────────────────────────────────
FROM maven:3.9.6-eclipse-temurin-17 AS builder

WORKDIR /app

# Copiar pom.xml primero para aprovechar el cache de capas de Docker
# (si solo cambia código fuente, Maven no re-descarga dependencias)
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Copiar el resto del código fuente y compilar
COPY src ./src
RUN mvn clean package -DskipTests -q

# ── Stage 2: Runtime ─────────────────────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine

# ca-certificates es necesario para que sslrootcert=system funcione con Supabase
RUN apk add --no-cache ca-certificates

WORKDIR /app

# Copiar solo el JAR generado desde el stage de build
COPY --from=builder /app/target/barfinder-1.0.0.jar app.jar

# Puerto en el que Spring Boot escucha
EXPOSE 8080

# Activar perfil de producción (Supabase como DB)
# La variable SUPABASE_DB_PASSWORD debe configurarse en Render → Environment
ENV SPRING_PROFILES_ACTIVE=prod

ENTRYPOINT ["java", "-jar", "app.jar"]
