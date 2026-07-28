# 🍹 BarFinder — Backend API

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.3-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue.svg)](https://www.postgresql.org/)
[![AWS Cognito](https://img.shields.io/badge/AWS-Cognito-FF9900.svg)](https://aws.amazon.com/cognito/)
[![Docker](https://img.shields.io/badge/Docker-Enabled-2496ED.svg)](https://www.docker.com/)

**BarFinder** es una plataforma API RESTful desarrollada con Spring Boot y Java 17 diseñada para la gestión, descubrimiento, reservas y programas de fidelización en la industria gastronómica y de bares. 

El sistema cuenta con una arquitectura stateless robusta respaldada por **AWS Cognito** para la autenticación distribuida basada en JWT, persistencia relacional con **PostgreSQL** (local y Supabase), documentación interactiva mediante **OpenAPI 3 / Swagger UI**, y aseguramiento de calidad de código con **Checkstyle** y **OWASP Dependency-Check**.

---

## 📋 Tabla de Contenidos

- [Características Principales](#-características-principales)
- [Stack Tecnológico](#-stack-tecnológico)
- [Arquitectura de Módulos](#-arquitectura-de-módulos)
- [Integraciones](#-integraciones)
- [Variables de Entorno](#-variables-de-entorno)
- [Instrucciones de Instalación y Ejecución](#-instrucciones-de-instalación-y-ejecución)
  - [Requisitos Previos](#requisitos-previos)
  - [Opción 1: Despliegue Local con Docker Compose (Recomendado)](#opción-1-despliegue-local-con-docker-compose-recomendado)
  - [Opción 2: Ejecución Local desde IDE / Maven](#opción-2-ejecución-local-desde-ide--maven)
  - [Opción 3: Despliegue en Producción (Render)](#opción-3-despliegue-en-producción-render)
- [Calidad de Código y Pruebas](#-calidad-de-código-y-pruebas)
- [Documentación de la API (Swagger)](#-documentación-de-la-api-swagger)

---

## ✨ Características Principales

- **Gestión de Autenticación Stateless**: Registro, confirmación de correo y login de usuarios mediante AWS Cognito e integración con Spring Security Resource Server (JWT).
- **Gestión de Locales y Sucursales**: Administración de bares, ubicaciones y catálogos de productos.
- **Sistema de Reservas**: Control de reservas de clientes en sucursales en tiempo real.
- **Programa de Fidelización y Puntos**: Acumulación y canje de puntos por visitas y consumos.
- **Seguridad Integrada**: Validación estricta de tokens JWT en cada endpoint protegido y soporte CORS configurable.
- **Monitorización de Salud**: Integración con Spring Boot Actuator para health checks en entornos en la nube.

---

## 🛠️ Stack Tecnológico

| Categoría | Tecnología / Librería | Versión | Descripción |
| :--- | :--- | :--- | :--- |
| **Lenguaje** | OpenJDK | 17 | Entorno de ejecución principal |
| **Framework** | Spring Boot | 3.2.3 | Framework base para API REST |
| **Seguridad** | Spring Security OAuth2 Resource Server | 3.2.3 | Autenticación y autorización basada en JWT |
| **SDK Cloud** | AWS SDK for Java (Cognito IDP) | 2.25.11 | Comunicación con AWS Cognito Identity Provider |
| **Persistencia** | Spring Data JPA / Hibernate | 3.2.3 | Mapeo objeto-relacional y repositorios JPA |
| **Base de Datos** | PostgreSQL / Supabase | 16 | Motor relacional de almacenamiento |
| **Documentación** | Springdoc OpenAPI UI | 2.5.0 | Generación de especificación OpenAPI 3 y UI interactiva |
| **Calidad de Código** | Maven Checkstyle Plugin | 3.3.1 | Verificación del estándar de codificación Java |
| **Seguridad de Deps.**| OWASP Dependency-Check | 9.0.9 | Detección de vulnerabilidades (CVEs) en librerías |
| **Contenedores** | Docker & Docker Compose | Multi-stage | Empaquetado liviano y orquestación multi-servicio |

---

## 🧱 Arquitectura de Módulos

El proyecto sigue una estructura modular por dominio dentro del paquete `com.tallerwebi`:

```text
src/main/java/com/tallerwebi/
├── auth/           # Controladores, servicios y DTOs de autenticación y Cognito
├── usuario/        # Entidades y gestión de perfiles de usuario
├── local/          # Administración de información de locales
├── sucursal/       # Gestión de sucursales físicas de bares
├── reserva/        # Gestión y lógica de reservas de mesas
├── fidelizacion/   # Sistema de puntos, beneficios y recompensas
├── visita/         # Registro de visitas de usuarios a sucursales
├── item/           # Productos, cartas y menúes gastronómicos
├── config/         # Configuraciones de Spring Security, CORS, OpenAPI y AWS Beans
└── shared/         # Excepciones globales, DTOs compartidos y utilidades
```

---

## 🔌 Integraciones

### 1. AWS Cognito Identity Provider
Utilizado como proveedor de identidad de usuarios (IdP).
- **Registro y Confirmación**: Envío de solicitudes de registro y códigos de verificación por correo electrónico.
- **Validación de JWT**: Spring Security recupera el conjunto de claves públicas JWK (`/.well-known/jwks.json`) expuesto por el User Pool de Cognito para verificar la firma de cada Bearer Token en los endpoints protegidos.

### 2. Base de Datos PostgreSQL / Supabase
- **Perfil `local`**: Conexión a un contenedor local de PostgreSQL orquestado con Docker Compose.
- **Perfil `prod`**: Conexión remota a la instancia de PostgreSQL alojada en **Supabase** mediante su **Transaction Pooler (Supavisor)** en el puerto 6543, optimizado con la directiva `prepareThreshold=0` para compatibilidad con pooling de conexiones.

### 3. Render (Cloud Hosting)
Despliegue automatizado mediante Render Blueprints (`render.yaml`) utilizando compilación Multi-stage Docker para optimizar el tamaño de la imagen final.

---

## 🔑 Variables de Entorno

El proyecto se configura dinámicamente mediante variables de entorno en los archivos `application.yml`, `application-local.yml` y `application-prod.yml`.

> ⚠️ **Nota de Seguridad**: Nunca exponga ni comparta claves secretas en repositorios públicos.

| Variable | Descripción | Valor por Defecto / Ejemplo | Perfil Requerido |
| :--- | :--- | :--- | :--- |
| `SPRING_PROFILES_ACTIVE` | Perfil de configuración de Spring activa | `local` (o `prod`) | Todos |
| `AWS_REGION` | Región AWS donde reside el User Pool | `us-east-2` | Todos |
| `AWS_COGNITO_USER_POOL_ID` | Identificador del User Pool de AWS Cognito | `<tu_user_pool_id>` | Todos |
| `AWS_COGNITO_CLIENT_ID` | Client ID de la App registrada en Cognito | `<tu_client_id>` | Todos |
| `AWS_COGNITO_CLIENT_SECRET` | Client Secret de la App en Cognito | `<tu_client_secret>` | Todos |
| `SUPABASE_DB_PASSWORD` | Contraseña del usuario `postgres` en Supabase | N/A (Secreto) | `prod` |

---

## 🚀 Instrucciones de Instalación y Ejecución

### Requisitos Previos

Asegúrate de contar con los siguientes elementos instalados en tu sistema:
- **Java JDK 17** o superior.
- **Apache Maven 3.9+** (opcional si se utiliza Docker).
- **Docker Desktop** (en Windows/macOS) o **Docker Engine** (en Linux).

---

### Opción 1: Despliegue Local con Docker Compose (Recomendado)

Esta opción levanta automáticamente la base de datos PostgreSQL local y el contenedor del backend integrados dentro de una misma red privada.

1. **Clonar el repositorio**:
   ```bash
   git clone https://github.com/tu-usuario/barfinder-java.git
   cd barfinder-java
   ```

2. **Crear archivo de variables de entorno `.env`** (opcional, si se requiere sobreescribir valores de Cognito):
   ```env
   AWS_REGION=us-east-2
   AWS_COGNITO_USER_POOL_ID=tu_user_pool_id
   AWS_COGNITO_CLIENT_ID=tu_client_id
   AWS_COGNITO_CLIENT_SECRET=tu_client_secret
   ```

3. **Construir y levantar los contenedores**:
   ```bash
   docker compose up --build
   ```

4. **Verificar estado de la aplicación**:
   - El backend estará disponible en: `http://localhost:8080`
   - La base de datos estará disponible en el puerto local `5432`

5. **Detener los servicios**:
   ```bash
   docker compose down
   ```

---

### Opción 2: Ejecución Local desde IDE / Maven

Si deseas desarrollar o depurar el código directamente desde tu IDE (IntelliJ IDEA, Eclipse, VS Code):

1. **Levantar únicamente el servicio de PostgreSQL en Docker**:
   ```bash
   docker compose up -d postgres
   ```

2. **Compilar el proyecto e instalar dependencias**:
   ```bash
   mvn clean package -DskipTests
   ```

3. **Iniciar el servidor Spring Boot con perfil `local`**:
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=local
   ```

---

### Opción 3: Despliegue en Producción (Render)

El proyecto incluye un archivo `render.yaml` preconfigurado.

1. Conecta este repositorio en la consola de **Render**.
2. Render detectará automáticamente el archivo de Blueprint `render.yaml` y construirá la aplicación utilizando el `Dockerfile` multi-stage.
3. Define en el panel de Render la variable secreta `SUPABASE_DB_PASSWORD` y las correspondientes variables de AWS Cognito.

---

## 🧪 Calidad de Código y Pruebas

### Correr Pruebas Unitarias e Integración
```bash
mvn clean test
```

### Análisis Estático de Código (Checkstyle)
El proyecto utiliza un conjunto de reglas en `checkstyle.xml` para garantizar la calidad y coherencia del código Java:
```bash
mvn checkstyle:check
```

### Escaneo de Seguridad de Dependencias (OWASP)
Para verificar vulnerabilidades conocidas en las dependencias declaradas en el `pom.xml`:
```bash
mvn dependency-check:check
```

---

## 📚 Documentación de la API (Swagger)

Una vez iniciado el servidor (en entorno local o desarrollo), puedes acceder a la especificación interactiva y explorar los endpoints expuestos:

- **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI JSON**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)
- **Health Check (Actuator)**: [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)