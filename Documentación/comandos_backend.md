# 💻 Guía de Comandos del Backend (BarFinder)

Esta guía contiene los comandos de consola más utilizados para el desarrollo, testing y despliegue del backend de BarFinder. 
Todos los comandos deben ejecutarse desde la raíz del proyecto backend (donde se encuentra el archivo `pom.xml` y `docker-compose.yml`).

---

## 🐳 1. Comandos de Infraestructura (Docker)
Estos comandos gestionan nuestra base de datos PostgreSQL y cualquier otro servicio externo que corra en contenedores.

| Comando | Para qué sirve | ¿Cuándo usarlo? |
| :--- | :--- | :--- |
| `docker compose up -d` | Levanta los servicios (PostgreSQL) en segundo plano (*detached mode*). | **Siempre** antes de arrancar la aplicación en desarrollo. |
| `docker compose down` | Apaga y elimina los contenedores y redes creadas. | Cuando terminás de trabajar o querés reiniciar la base de datos de cero. |
| `docker compose stop` | Solo pausa los contenedores sin eliminarlos. | Para liberar memoria RAM en tu PC sin destruir el contenedor. |
| `docker ps` | Lista todos los contenedores que están corriendo actualmente. | Para verificar si el puerto 5432 realmente está ocupado por tu base de datos. |
| `docker logs -f <nombre_contenedor>` | Muestra la consola en tiempo real de un contenedor específico. | Si Spring Boot dice "Connection Refused", usá esto para ver si la base de datos tuvo un error al encender. |

---

## ☕ 2. Comandos de Compilación y Ejecución (Maven / Spring Boot)
Maven (`mvn`) es nuestra herramienta de construcción. Se encarga de descargar librerías, compilar el código Java y empaquetarlo.

| Comando | Para qué sirve | ¿Cuándo usarlo? |
| :--- | :--- | :--- |
| `mvn spring-boot:run` | Inicia el servidor local de Spring Boot (normalmente en el puerto 8080). | Es el comando principal de trabajo para levantar la API REST. |
| `mvn clean` | Elimina la carpeta `target/`, borrando todo el código compilado previamente. | Cuando el IDE "se vuelve loco", muestra errores fantasma o los cambios nuevos no se reflejan. (Obliga a recompilar de cero). |
| `mvn compile` | Solo compila el código fuente verificando errores de sintaxis (sin levantar el servidor). | Para hacer un chequeo rápido de que no hay errores de Java antes de hacer un commit en Git. |
| `mvn clean spring-boot:run` | Comando combinado: Borra lo viejo, recompila todo fresco y levanta el servidor. | Muy recomendado si cambiaste dependencias en el `pom.xml` o configuraciones en el `application.yml`. |

---

## 🧪 3. Comandos de Testing (Pruebas Automatizadas)
Antes de enviar código a producción, debemos garantizar que no rompimos nada existente.

| Comando | Para qué sirve | ¿Cuándo usarlo? |
| :--- | :--- | :--- |
| `mvn test` | Ejecuta toda la suite de pruebas unitarias e integrativas (JUnit/Mockito). | Antes de hacer un *push* a GitHub o dar por terminada una funcionalidad (Ticket de Jira). |
| `mvn test -Dtest="NombreDeLaClaseTest"` | Corre únicamente las pruebas de una clase específica. | Cuando estás arreglando un bug particular y no querés esperar a que corran los 50+ tests del sistema. |

---

## 🚀 4. Comandos de Despliegue (Producción)
Estos comandos preparan la aplicación para ser subida a un servidor real (como AWS, Render o Heroku).

| Comando | Para qué sirve |
| :--- | :--- |
| `mvn clean package` | Limpia, compila, corre todos los tests y, si pasan, empaqueta toda la aplicación en un archivo `.jar` ejecutable dentro de la carpeta `target/`. |
| `mvn clean package -DskipTests` | Hace lo mismo que el anterior, pero **saltea** la ejecución de los tests. |

---

## 🛡️ 5. Calidad de Código y Seguridad (Análisis Estático)
Herramientas de auditoría automatizada en Maven para garantizar la seguridad, robustez y cumplimiento de buenas prácticas en el código fuente.

| Comando | Para qué sirve | ¿Cuándo usarlo? |
| :--- | :--- | :--- |
| `mvn spotbugs:check` | Analiza el bytecode compilado en busca de posibles bugs lógicos, malas prácticas y vulnerabilidades de seguridad (mediante el plugin FindSecBugs). Falla la compilación si detecta infracciones no excluidas en `spotbugs-exclude.xml`. | Antes de hacer un *push* o abrir un Pull Request (PR) a la rama principal. *(Recomendado: `mvn compile spotbugs:check` si hiciste cambios recientes en el código).* |
| `mvn spotbugs:gui` | Abre una interfaz gráfica interactiva en una ventana para inspeccionar visualmente cada bug reportado con su descripción detallada y línea de código. | Cuando `spotbugs:check` reporte errores y necesites depurarlos de forma más cómoda que leyendo la consola. |
