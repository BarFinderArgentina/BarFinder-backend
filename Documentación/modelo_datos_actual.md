# 🏛️ Modelo de Datos y Arquitectura de Persistencia Actual (BarFinder)

Este documento detalla la estructura completa de base de datos y dominio del backend de BarFinder, actualizado tras la refactorización para soportar **Establecimientos Gastronómicos** genéricos (bares, restaurantes, cafeterías, etc.) y el sistema desacoplado de **Menús Dinámicos con Doble Bandera y Secciones**.

---

## 1. Diagrama de Clases y Entidades del Dominio

El siguiente diagrama modela todas las entidades JPA, sus jerarquías de herencia y sus relaciones de navegación y multiplicidad actuales:

```mermaid
classDiagram
    direction TB

    %% -------------------------------------------------------------
    %% JERARQUÍA DE USUARIOS
    %% -------------------------------------------------------------
    class User {
        <<abstract>>
        +UUID id
        +String cognitoId
        +String email
        +String username
        +String password
        +String fullName
        +String phone
        +String profilePictureUrl
        +LocalDate createdAt
        +Boolean active
        +getRole() UserRole
    }

    class Customer {
        +LocalDate birthDate
        +Integer accumulatedPoints
    }

    class Owner {
        +String cuit
        +String companyName
        +String taxStatus
        +String cbu
        +String idFrontUrl
        +String idBackUrl
        +String bylawsUrl
    }

    class Manager {
        +String cuil
        +String contactPhone
    }

    User <|-- Customer : JOINED
    User <|-- Owner : JOINED
    User <|-- Manager : JOINED

    class PasswordResetToken {
        +UUID id
        +String token
        +LocalDateTime expiryDate
        +isExpired() boolean
    }
    PasswordResetToken "0..*" --> "1" User : user_id

    %% -------------------------------------------------------------
    %% DIRECCIONES
    %% -------------------------------------------------------------
    class Address {
        <<abstract>>
        +UUID id
        +String addressText
        +String locality
        +double latitude
        +double longitude
    }

    class BranchAddress {
    }
    Address <|-- BranchAddress : JOINED

    %% -------------------------------------------------------------
    %% MARCA Y SUCURSALES (ESTABLECIMIENTOS GASTRONÓMICOS)
    %% -------------------------------------------------------------
    class EstablishmentType {
        <<enumeration>>
        BAR
        RESTAURANT
        CAFE
        BREWERY
        BODEGON
        FAST_FOOD
    }

    class Brand {
        +UUID id
        +String name
    }
    Brand "0..*" --> "0..1" Owner : owner_id

    class BrandSubscription {
        +UUID id
        +LocalDate startDate
        +LocalDate endDate
        +SubscriptionStatus status
    }
    BrandSubscription "1" --> "1" Brand : brand_id

    class Branch {
        +UUID id
        +String name
        +EstablishmentType establishmentType
        +Long capacity
        +Boolean acceptsReservations
        +Integer reservationToleranceMinutes
        +String qrToken
        +List~String~ vibeTags
    }
    Branch --> EstablishmentType : establishmentType
    Branch "0..*" --> "1" Brand : brand_id
    Branch "0..*" --> "0..1" Manager : manager_id
    Branch "1" --> "0..1" BranchAddress : address_id

    class Schedule {
        +UUID id
        +DayOfWeek day
        +Time openingTime
        +Time closingTime
    }
    Schedule "0..*" --> "1" Branch : branch_id

    %% -------------------------------------------------------------
    %% SISTEMA DE MENÚS DINÁMICOS Y PRODUCTOS
    %% -------------------------------------------------------------
    class Menu {
        +UUID id
        +String name
        +Boolean isActive
        +LocalTime startTime
        +LocalTime endTime
        +isCurrentlyAvailable() boolean
        +isAvailableAt(LocalTime time) boolean
    }
    Menu "0..*" --> "1" Branch : branch_id

    class MenuSection {
        +UUID id
        +String name
        +Integer orderIndex
    }
    MenuSection "0..*" --> "1" Menu : menu_id

    class Product {
        +UUID id
        +String name
        +String normalizedName
        +String description
        +String imageUrl
        +ProductCategory category
        +ProductType type
    }
    Product "0..*" --> "0..1" Brand : brand_id

    class MenuItem {
        +UUID id
        +Double price
        +Boolean available
        +Boolean active
        +Boolean outOfStock
        +Double averageRating
        +Long ratingsCount
        +getBranch() Branch
    }
    MenuItem "0..*" --> "1" MenuSection : menu_section_id
    MenuItem "0..*" --> "1" Product : product_id

    %% -------------------------------------------------------------
    %% OPERACIÓN B2C: RESERVAS, VISITAS Y RESEÑAS
    %% -------------------------------------------------------------
    class Reservation {
        +UUID id
        +Integer partySize
        +LocalDateTime reservationDateTime
        +ReservationStatus status
    }
    Reservation "0..*" --> "1" Customer : customer_id
    Reservation "0..*" --> "1" Branch : branch_id

    class Visit {
        +UUID id
        +VisitOrigin origin
        +LocalDateTime visitDate
        +VisitStatus status
        +Boolean penaltyApplied
    }
    Visit "0..*" --> "1" Customer : customer_id
    Visit "0..*" --> "1" Branch : branch_id
    Visit "0..*" --> "0..1" Reservation : reservation_id

    class Review {
        +UUID id
        +Integer rating
        +String comment
        +String photoUrl
        +LocalDateTime createdAt
    }
    Review "0..*" --> "1" Visit : visit_id
    Review "0..*" --> "1" MenuItem : menu_item_id

    %% -------------------------------------------------------------
    %% FIDELIZACIÓN Y GAMIFICACIÓN
    %% -------------------------------------------------------------
    class Reward {
        +UUID id
        +String name
        +String description
        +Integer pointsRequired
    }

    class Redemption {
        +UUID id
        +LocalDateTime redemptionDate
        +String status
    }
    Redemption "0..*" --> "1" Customer : customer_id
    Redemption "0..*" --> "1" Branch : branch_id
    Redemption "0..*" --> "1" Reward : reward_id
```

---

## 2. Diccionario de Datos: Esquema de Tablas y Columnas

A continuación se detalla cada una de las 21 tablas que componen la base de datos relacional de BarFinder, describiendo su propósito operativo y el contenido técnico de cada columna.

---

### 1. `app_user`
- **Propósito:** Tabla base de la jerarquía de usuarios mediante estrategia `InheritanceType.JOINED`. Concentra la identidad común, canales de contacto y sincronización con el proveedor de identidad federado (AWS Cognito).

| Columna | Tipo SQL | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | **PK**, NOT NULL | Identificador único universal del usuario. |
| `cognito_id` | `VARCHAR(255)` | UNIQUE, NOT NULL | Identificador único (`sub`) emitido por AWS Cognito User Pool. |
| `email` | `VARCHAR(255)` | UNIQUE, NOT NULL | Correo electrónico principal del usuario para login y notificaciones. |
| `username` | `VARCHAR(255)` | UNIQUE, NULLABLE | Nombre de usuario público y único utilizado también como identificador de login en AWS Cognito. |
| `password` | `VARCHAR(255)` | NULLABLE | Hash local opcional (la autenticación oficial delega en Cognito). |
| `full_name` | `VARCHAR(255)` | NULLABLE | Nombre y apellido completo de la persona. |
| `phone` | `VARCHAR(255)` | NULLABLE | Número telefónico de contacto principal. |
| `profile_picture_url` | `VARCHAR(255)` | NULLABLE | Enlace a la imagen de avatar del perfil (alojada en S3 o proveedor federado). |
| `created_at` | `DATE` | NULLABLE | Fecha de registro inicial en la plataforma. |
| `is_active` | `BOOLEAN` | NULLABLE | Indicador de estado de cuenta habilitada / deshabilitada. |

---

### 2. `customer`
- **Propósito:** Extensión de `app_user` para usuarios consumidores finales (clientes B2C). Mantiene su perfil social, fecha de cumpleaños y saldo de puntos.

| Columna | Tipo SQL | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | **PK**, **FK** (`app_user.id`) | Clave primaria y foránea compartida que enlaza con la identidad base. |
| `birth_date` | `DATE` | NULLABLE | Fecha de nacimiento (para validación de mayoría de edad comercial). |
| `accumulated_points` | `INTEGER` | NULLABLE | Puntos acumulados en el módulo de gamificación y fidelización. |

---

### 3. `owner`
- **Propósito:** Extensión de `app_user` para comerciantes y apoderados legales de las firmas comerciales. Almacena documentación impositiva y bancaria.

| Columna | Tipo SQL | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | **PK**, **FK** (`app_user.id`) | Clave foránea que enlaza con la identidad base en `app_user`. |
| `cuit` | `VARCHAR(255)` | UNIQUE, NULLABLE | Clave Única de Identificación Tributaria fiscal ante AFIP. |
| `company_name` | `VARCHAR(255)` | NULLABLE | Razón social formal de la sociedad o titular (ej. "Temple Bar S.R.L."). |
| `tax_status` | `VARCHAR(255)` | NULLABLE | Condición impositiva (ej. "Responsable Inscripto", "Monotributo"). |
| `cbu` | `VARCHAR(255)` | NULLABLE | Clave Bancaria Uniforme (22 dígitos) para transferencias y cobros. |
| `id_front_url` | `VARCHAR(255)` | NULLABLE | URL de la imagen del frente del DNI del titular legal. |
| `id_back_url` | `VARCHAR(255)` | NULLABLE | URL de la imagen del dorso del DNI del titular legal. |
| `bylaws_url` | `VARCHAR(255)` | NULLABLE | URL del archivo PDF del estatuto social o contrato constitutivo de la sociedad. |

---

### 4. `manager`
- **Propósito:** Extensión de `app_user` para encargados operativos asignados a la supervisión física de una sucursal.

| Columna | Tipo SQL | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | **PK**, **FK** (`app_user.id`) | Clave foránea que enlaza con `app_user`. |
| `cuil` | `VARCHAR(255)` | UNIQUE, NULLABLE | Código Único de Identificación Laboral del encargado. |
| `contact_phone` | `VARCHAR(255)` | NULLABLE | Teléfono laboral directo del encargado para emergencias del local. |

---

### 5. `password_reset_token`
- **Propósito:** Registra tokens de seguridad temporales para flujos de recuperación y restablecimiento de contraseña.

| Columna | Tipo SQL | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | **PK**, NOT NULL | Identificador único del registro de token. |
| `token` | `VARCHAR(255)` | UNIQUE, NOT NULL | Hash o cadena aleatoria segura enviada por email al usuario. |
| `expiry_date` | `TIMESTAMP` | NOT NULL | Fecha y hora exacta en la que expira la validez del token (+24h). |
| `user_id` | `UUID` | **FK** (`app_user.id`), NOT NULL | Usuario solicitante del cambio de contraseña. |

---

### 6. `brand`
- **Propósito:** Marca o firma comercial gastronómica. Es propietaria del catálogo maestro de productos y agrupa a una o múltiples sucursales físicas.

| Columna | Tipo SQL | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | **PK**, NOT NULL | Identificador de la marca. |
| `name` | `VARCHAR(255)` | NOT NULL | Nombre comercial o denominación de la marca (ej. "Temple Bar"). |
| `owner_id` | `UUID` | **FK** (`owner.id`), NULLABLE | Titular dueño de la marca comercial. |

---

### 7. `brand_subscription`
- **Propósito:** Administra el estado comercial y licenciamiento SaaS de la marca dentro de la plataforma.

| Columna | Tipo SQL | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | **PK**, NOT NULL | Identificador de la suscripción. |
| `start_date` | `DATE` | NULLABLE | Fecha de inicio del ciclo de facturación vigente. |
| `end_date` | `DATE` | NULLABLE | Fecha de finalización o renovación del ciclo. |
| `status` | `VARCHAR(255)` | NULLABLE | Estado del servicio (`ACTIVE`, `FREE_TRIAL`, `EXPIRED`, `CANCELLED`). |
| `brand_id` | `UUID` | **FK** (`brand.id`), UNIQUE | Marca asociada (relación 1:1). |

---

### 8. `address`
- **Propósito:** Tabla base de ubicación espacial (estrategia `JOINED`). Almacena el texto postal y coordenadas geográficas.

| Columna | Tipo SQL | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | **PK**, NOT NULL | Identificador único del punto geográfico. |
| `address_text` | `VARCHAR(255)` | NOT NULL | Calle y numeración física (ej. "Costa Rica 4677"). |
| `locality` | `VARCHAR(255)` | NOT NULL | Barrio, localidad y ciudad (ej. "Palermo, CABA"). |
| `latitude` | `DOUBLE PRECISION`| NOT NULL | Latitud decimal GPS para cálculo de distancia y radio en mapa. |
| `longitude` | `DOUBLE PRECISION`| NOT NULL | Longitud decimal GPS para cálculo de distancia y mapa. |

---

### 9. `branch_address`
- **Propósito:** Extensión de `address` asociada a una sucursal específica.

| Columna | Tipo SQL | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | **PK**, **FK** (`address.id`) | Enlace 1:1 con la tabla `address`. |

---

### 10. `branch`
- **Propósito:** Local físico o punto de venta gastronómico (bar, restaurante, cafetería, etc.). Es el nodo operativo central donde ocurren las reservas, visitas, cartas y consumo.

| Columna | Tipo SQL | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | **PK**, NOT NULL | Identificador único de la sucursal. |
| `name` | `VARCHAR(255)` | NOT NULL | Nombre distintivo del local (ej. "Temple Craft Palermo"). |
| `establishment_type`| `VARCHAR(50)` | NOT NULL, DEFAULT `'BAR'`, CHECK | Clasificación gastronómica (`BAR`, `RESTAURANT`, `CAFE`, `BREWERY`, `BODEGON`, `FAST_FOOD`). |
| `capacity` | `BIGINT` | NULLABLE | Aforo o capacidad comensal máxima del establecimiento. |
| `accepts_reservations`| `BOOLEAN` | NULLABLE | Bandera que habilita la gestión de reservas en la app. |
| `reservation_tolerance_minutes` | `INTEGER` | NULLABLE | Tolerancia en minutos antes de cancelar o penalizar no-shows. |
| `qr_token` | `VARCHAR(255)` | UNIQUE, NULLABLE | Código o cadena embebida en el QR físico para validación de check-in. |
| `brand_id` | `UUID` | **FK** (`brand.id`), NOT NULL | Marca comercial a la que pertenece la sucursal. |
| `manager_id` | `UUID` | **FK** (`manager.id`), NULLABLE | Encargado asignado al turno/local. |
| `address_id` | `UUID` | **FK** (`branch_address.id`), NULLABLE | Dirección física y coordenadas geográficas. |

---

### 11. `branch_vibe_tag`
- **Propósito:** Colección de etiquetas de ambientación y música (`@ElementCollection`) asociadas a una sucursal.

| Columna | Tipo SQL | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `branch_id` | `UUID` | **FK** (`branch.id`), NOT NULL | Sucursal a la que pertenece la etiqueta. |
| `vibe_tag` | `VARCHAR(255)` | NULLABLE | Etiqueta de vibra/estilo (ej. "Craft Beer", "Rooftop", "DJ Sets", "After Work"). |

---

### 12. `schedule`
- **Propósito:** Franja horaria de apertura y cierre de la sucursal organizada por día de la semana.

| Columna | Tipo SQL | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | **PK**, NOT NULL | Identificador único del horario. |
| `day` | `VARCHAR(255)` | NULLABLE | Día (`MONDAY`, `TUESDAY`, `WEDNESDAY`, `THURSDAY`, `FRIDAY`, `SATURDAY`, `SUNDAY`). |
| `opening_time` | `TIME` | NOT NULL | Hora de apertura del local. |
| `closing_time` | `TIME` | NOT NULL | Hora de cierre del local. |
| `branch_id` | `UUID` | **FK** (`branch.id`), NULLABLE | Sucursal a la que aplica este horario. |

---

### 13. `menu`
- **Propósito:** Cartas o menús independientes ofrecidos por una sucursal (ej. "Menú Ejecutivo", "Carta de Tragos", "Brunch"), equipados con doble bandera de disponibilidad.

| Columna | Tipo SQL | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | **PK**, NOT NULL | Identificador único del menú. |
| `name` | `VARCHAR(255)` | NOT NULL | Nombre distintivo de la carta (ej. "Menú Almuerzo", "Carta de Cervezas"). |
| `is_active` | `BOOLEAN` | NOT NULL, DEFAULT `true` | Bandera manual de activación/desactivación por el comerciante. |
| `start_time` | `TIME` | NULLABLE | Hora de inicio de disponibilidad (NULL = disponible todo el día). |
| `end_time` | `TIME` | NULLABLE | Hora de finalización de disponibilidad (soporta rangos que cruzan la medianoche). |
| `branch_id` | `UUID` | **FK** (`branch.id`), NOT NULL | Sucursal gastronómica dueña del menú. |

---

### 14. `menu_section`
- **Propósito:** Secciones o categorías visuales dentro de una carta (ej. "Entradas", "Pastas Caseras", "Cafetería de Especialidad", "Postres").

| Columna | Tipo SQL | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | **PK**, NOT NULL | Identificador único de la sección. |
| `name` | `VARCHAR(255)` | NOT NULL | Título de la sección o categoría. |
| `order_index` | `INTEGER` | NOT NULL, DEFAULT `0` | Posición numérica para el ordenamiento visual de la sección en la carta. |
| `menu_id` | `UUID` | **FK** (`menu.id`), NOT NULL | Menú al que pertenece la sección. |

---

### 15. `product`
- **Propósito:** Catálogo maestro de productos definido a nivel de marca comercial (`Brand`).

| Columna | Tipo SQL | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | **PK**, NOT NULL | Identificador del producto. |
| `name` | `VARCHAR(255)` | NOT NULL | Nombre comercial del artículo (ej. "Wolf IPA 500ml", "Hamburguesa Doble"). |
| `normalized_name` | `VARCHAR(255)` | NOT NULL, INDEXED | Nombre en minúsculas y sin acentos para búsqueda multitérmino. |
| `description` | `VARCHAR(255)` | NULLABLE | Descripción comercial de ingredientes o características. |
| `image_url` | `VARCHAR(255)` | NULLABLE | URL de la fotografía del producto. |
| `category` | `VARCHAR(255)` | NULLABLE | Categoría fija por Enum (`FOOD`, `DRINK`, `COCKTAILS`, `DESSERT`, `OTHER`). |
| `type` | `VARCHAR(255)` | NULLABLE | Tipo de presentación (`INDIVIDUAL`, `TO_SHARE`, `COMBO`, `PROMO`). |
| `brand_id` | `UUID` | **FK** (`brand.id`), NULLABLE | Marca propietaria del producto. |

---

### 16. `menu_item`
- **Propósito:** Publicación de un producto maestro en una sección de la carta, fijando precio, disponibilidad, stock y estadísticas de calificación.

| Columna | Tipo SQL | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | **PK**, NOT NULL | Identificador único del ítem en la sección de la carta. |
| `price` | `DOUBLE PRECISION`| NULLABLE | Precio de venta monetario del producto en esa sección. |
| `is_available` | `BOOLEAN` | NULLABLE | Habilita que el producto figure visible para los comensales. |
| `is_active` | `BOOLEAN` | NULLABLE | Borrado lógico del ítem en la carta. |
| `is_out_of_stock` | `BOOLEAN` | NOT NULL, DEFAULT `false` | Indica quiebre temporal de stock durante el despacho del servicio. |
| `average_rating` | `DOUBLE PRECISION`| NULLABLE | Promedio matemático de calificaciones verificadas recibidas (1.00 a 5.00). |
| `ratings_count` | `BIGINT` | NOT NULL, DEFAULT `0` | Cantidad total de calificaciones verificadas acumuladas. |
| `menu_section_id` | `UUID` | **FK** (`menu_section.id`), NOT NULL | Sección de la carta a la que pertenece el ítem. |
| `product_id` | `UUID` | **FK** (`product.id`), NULLABLE | Producto maestro publicado. |

*Restricción de Unicidad:* `uk_menu_item_section_product` UNIQUE (`menu_section_id`, `product_id`).

---

### 17. `reservation`
- **Propósito:** Reserva anticipada de mesa solicitada por un cliente en una fecha y sucursal determinada.

| Columna | Tipo SQL | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | **PK**, NOT NULL | Identificador de la reserva. |
| `party_size` | `INTEGER` | NULLABLE | Cantidad de personas que asistirán. |
| `reservation_date_time` | `TIMESTAMP` | NULLABLE | Fecha y hora pactada para la reserva. |
| `status` | `VARCHAR(255)` | NULLABLE | Estado (`PENDING`, `CONFIRMED`, `CANCELLED`, `COMPLETED`, `NO_SHOW`). |
| `customer_id` | `UUID` | **FK** (`customer.id`), NULLABLE | Cliente titular de la reserva. |
| `branch_id` | `UUID` | **FK** (`branch.id`), NULLABLE | Sucursal donde se realizó la reserva. |

---

### 18. `visit`
- **Propósito:** Registro de presencia física del cliente en el local (vía escaneo QR o asistencia de reserva). Habilita la gamificación y las reseñas auditadas.

| Columna | Tipo SQL | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | **PK**, NOT NULL | Identificador único de la visita. |
| `origin` | `VARCHAR(255)` | NULLABLE | Tipo de llegada (`RESERVATION` o `WALK_IN`). |
| `visit_date` | `TIMESTAMP` | NULLABLE | Momento exacto del check-in presencial. |
| `status` | `VARCHAR(255)` | NULLABLE | Estado de la visita (`PENDING`, `ACTIVE`, `COMPLETED`, `CANCELLED`). |
| `penalty_applied` | `BOOLEAN` | NULLABLE | Indica si se aplicó penalización por falta o mal comportamiento. |
| `customer_id` | `UUID` | **FK** (`customer.id`), NULLABLE | Cliente que asiste físicamente. |
| `branch_id` | `UUID` | **FK** (`branch.id`), NULLABLE | Sucursal donde se detectó el check-in. |
| `reservation_id` | `UUID` | **FK** (`reservation.id`), NULLABLE | Reserva vinculada (si la visita provino de una reserva previa). |

*Índice Único Parcial:* `uk_visit_active_customer_branch` en `(customer_id, branch_id) WHERE status = 'ACTIVE'`.

---

### 19. `review`
- **Propósito:** Opinión y valoración de 1 a 5 estrellas emitida por un cliente sobre un `menu_item` puntual que consumió en una `visit` certificada.

| Columna | Tipo SQL | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | **PK**, NOT NULL | Identificador único de la reseña. |
| `rating` | `INTEGER` | NOT NULL, CHECK (1..5) | Puntuación obligatoria del 1 al 5. |
| `comment` | `VARCHAR(1000)`| NULLABLE | Comentario cualitativo del usuario. |
| `photo_url` | `VARCHAR(500)` | NULLABLE | URL de la foto del plato o trago subida por el comensal. |
| `visit_id` | `UUID` | **FK** (`visit.id`), NOT NULL | Visita activa o completada que certifica el consumo. |
| `menu_item_id` | `UUID` | **FK** (`menu_item.id`), NOT NULL | Ítem específico calificado. |
| `created_at` | `TIMESTAMP` | NOT NULL, DEFAULT `CURRENT_TIMESTAMP` | Fecha y hora de publicación de la reseña. |

*Restricción de Unicidad:* `uk_review_visit_menu_item` UNIQUE (`visit_id`, `menu_item_id`).

---

### 20. `reward`
- **Propósito:** Catálogo de recompensas y beneficios que los comensales pueden canjear canjeando sus puntos acumulados.

| Columna | Tipo SQL | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | **PK**, NOT NULL | Identificador de la recompensa. |
| `name` | `VARCHAR(255)` | NOT NULL | Título del premio (ej. "Pinta artesanal de bienvenida"). |
| `description` | `VARCHAR(255)` | NULLABLE | Términos y condiciones del canje. |
| `points_required` | `INTEGER` | NOT NULL | Cantidad de puntos necesarios para desbloquear la recompensa. |

---

### 21. `redemption`
- **Propósito:** Registro transaccional que documenta el canje de una recompensa por parte de un comensal en un establecimiento.

| Columna | Tipo SQL | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | **PK**, NOT NULL | Identificador único de la redención. |
| `redemption_date` | `TIMESTAMP` | NULLABLE | Fecha y hora exacta del canje. |
| `status` | `VARCHAR(255)` | NULLABLE | Estado del canje (`PENDING`, `APPLIED`, `EXPIRED`, `CANCELLED`). |
| `customer_id` | `UUID` | **FK** (`customer.id`), NULLABLE | Cliente que realizó el canje. |
| `branch_id` | `UUID` | **FK** (`branch.id`), NULLABLE | Sucursal donde se hace efectivo el beneficio. |
| `reward_id` | `UUID` | **FK** (`reward.id`), NULLABLE | Recompensa canjeada. |
