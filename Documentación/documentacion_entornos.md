Informe de Arquitectura: Configuración de Entornos (Spring Boot)
En Spring Boot, el comportamiento de la aplicación se gestiona mediante Perfiles (Profiles). El sistema funciona por "capas": siempre carga un archivo base y luego le superpone (sobreescribe) las reglas del archivo específico del entorno en el que está corriendo.

En BarFinder, dividimos esta responsabilidad en 3 archivos fundamentales:

1. application.yml (El Cimiento Global)
Es el archivo principal. Contiene las reglas universales que la aplicación necesita para funcionar, sin importar si estás programando en tu notebook o si la app está subida a un servidor en internet.

Responsabilidad: Definir la identidad de la app y las integraciones de terceros que no cambian de un entorno a otro.

¿Cuándo se ejecuta? SIEMPRE. Es lo primero que lee Spring Boot al arrancar.

Contenido Clave:

spring.application.name: El nombre del proyecto (BarFinder).

spring.profiles.active: local: Le dice a Spring Boot que, por defecto, arranque en modo desarrollo (si no se le indica lo contrario).

Seguridad y AWS: Contiene las configuraciones de AWS Cognito (User Pool, Client ID, Secret) para que la autenticación de usuarios funcione en cualquier entorno.

CORS: Define qué dominios (como tu frontend en localhost:3000) tienen permiso para hacer peticiones a tu API.

2. application-local.yml (El Entorno de Desarrollo)
Es tu "patio de juegos". Contiene configuraciones pensadas para que el trabajo del programador sea rápido, automático y no importe si los datos se borran o se rompen.

Responsabilidad: Conectar con tu base de datos local (Docker) y automatizar la creación de tablas y datos de prueba.

¿Cuándo se ejecuta? Solo cuando estás programando en tu máquina (perfil local).

Contenido Clave:

Conexión Local: Apunta a localhost (o postgres en Docker) en el puerto 5432, usando credenciales simples (barfinder).

ddl-auto: update: (Automatización). Le permite a Hibernate crear, alterar o eliminar tablas en PostgreSQL automáticamente basándose en tus clases Java.

show-sql: true: Imprime en la consola todas las consultas SQL que hace la aplicación para que puedas debuggear.

Inicialización de Datos: Contiene la directiva defer-datasource-initialization: true para que, cada vez que levantes el servidor, se ejecute tu script data.sql y te llene la aplicación con los bares y menús de prueba.

3. application-prod.yml (El Entorno de Producción)
Es el archivo blindado. Contiene configuraciones estrictas de seguridad, rendimiento y estabilidad para cuando la aplicación está en vivo y siendo usada por clientes reales.

Responsabilidad: Conectar con la base de datos en la nube (Supabase), gestionar miles de conexiones concurrentes y proteger los datos a toda costa.

¿Cuándo se ejecuta? Solo en el servidor de despliegue, inyectando la variable de entorno SPRING_PROFILES_ACTIVE=prod.

Contenido Clave:

Conexión Cloud: Apunta a la URL oficial de Supabase (puerto 6543) utilizando el Transaction Pooler para soportar alto tráfico.

HikariCP: Configura el "pool de conexiones" (ej. maximum-pool-size: 5). Controla cuánto tiempo vive una conexión a la base de datos y evita que el servidor colapse por exceso de peticiones.

ddl-auto: validate: (Seguridad estricta). Prohíbe que el código Java altere la base de datos por sí solo. Solo verifica que las tablas existan. Protege los datos reales contra borrados accidentales si subís código con errores.

show-sql: false: Apaga los logs de SQL en la consola para no consumir memoria RAM innecesaria en el servidor.

💡 Resumen con una analogía
Imaginá que tu aplicación es un auto:

El application.yml es el chasis, el volante y el motor (siempre son los mismos).

El application-local.yml son gomas para andar por el barro y ruedas de entrenamiento (para probar sin miedo a chocar).

El application-prod.yml son neumáticos de Fórmula 1 y sistemas de seguridad activados (para correr a máxima velocidad en una pista real y sin margen de error).