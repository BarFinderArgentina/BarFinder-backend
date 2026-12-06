# 📋 BarFinder API — Contrato Oficial de Integración Frontend (Next.js)

Bienvenido a la documentación oficial del contrato de la API REST de **BarFinder**. Este documento está diseñado para el equipo frontend (Emmanuel) con el fin de facilitar la integración rápida, segura y tipada desde **Next.js (App Router)**.

---

## 1. Consideraciones Generales

### 1.1 Base URL
- **Desarrollo Local:** `http://localhost:8080/api/v1`
- **Producción:** `https://api.barfinder.com/api/v1` *(o dominio designado en deployment)*

Todos los endpoints descritos a continuación están prefijados por `/api/v1`.

### 1.2 Headers y Autenticación
Todas las peticiones que muten datos o consulten información privada deben incluir el header estándar de autorización HTTP:

```http
Authorization: Bearer <token>
Content-Type: application/json
```

> [!IMPORTANT]
> **¿Qué token enviar en el header `Authorization`?**  
> En Cognito se generan dos tokens principales: `accessToken` e `idToken`. **Se recomienda enviar el `idToken`** para las peticiones a la API de BarFinder, ya que incluye de manera embebida los claims de identidad (`email`, `sub`, `name`, `cognito:groups`), lo que permite que el backend resuelva al usuario sin necesidad de consultas adicionales. El backend valida estrictamente que la audiencia (`aud`) del `idToken` coincida con nuestro Client ID.

### 1.3 CORS y Ambientes
- En entorno local, CORS está configurado para aceptar peticiones con credenciales (`credentials: 'include'`) desde `http://localhost:3000`.
- Métodos permitidos: `GET, POST, PUT, DELETE, OPTIONS`.
- Headers permitidos: `Authorization, Content-Type`.

### 1.4 Rate Limiting (Políticas de Defensa DoS y Fuerza Bruta)
- Los endpoints bajo `/api/v1/auth/**` tienen un Rate Limiter activo de **15 peticiones por minuto por dirección IP**.
- Si un cliente excede este límite, la API responderá con un código HTTP `429 Too Many Requests`. El frontend debe capturar este código y mostrar un mensaje apropiado al usuario (ej. *"Demasiados intentos. Por favor espera un minuto."*).

---

## 2. Estructura Unificada de Errores

Todos los errores arrojados por el backend son interceptados y devuelven un objeto JSON con el contrato de la clase `ApiErrorResponse`.

### Formato Estándar
```typescript
interface ApiErrorResponse {
  timestamp: string;          // ISO-8601 (ej. "2026-11-15T17:00:00")
  status: number;             // Código HTTP (400, 401, 403, 404, 409, 429, 500)
  error: string;              // Razón estándar (ej. "Bad Request", "Conflict")
  message: string;            // Mensaje descriptivo para el usuario/desarrollador
  path: string;               // URI donde ocurrió el error
  fieldErrors?: Record<string, string>; // Mapa de campo -> mensaje de error (solo en 400)
}
```

### Ejemplos de Respuestas de Error para el Frontend

#### 400 Bad Request (Fallo en Validaciones de Formulario)
Devuelve el mapa `fieldErrors` para mapear los errores directamente sobre los inputs de UI (React Hook Form, Formik, etc.):
```json
{
  "timestamp": "2026-11-15T17:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "El nombre del menú es obligatorio",
  "path": "/api/v1/branches/3fa85f64-5717-4562-b3fc-2c963f66afa6/menus",
  "fieldErrors": {
    "name": "El nombre del menú es obligatorio",
    "email": "Formato de email inválido"
  }
}
```

#### 409 Conflict (Condición de Carrera o Duplicados)
Ocurre si se intenta registrar un email ya existente o si dos transacciones concurrentes violan restricciones de unicidad en la base de datos:
```json
{
  "timestamp": "2026-11-15T17:00:00",
  "status": 409,
  "error": "Conflict",
  "message": "El recurso ya existe o viola una restricción de unicidad de la base de datos",
  "path": "/api/v1/auth/register/customer"
}
```

#### 403 Forbidden (RBAC o IDOR)
Ocurre si el usuario no tiene el rol necesario (ej. `ROLE_CLIENTE` intentando crear un menú) o si intenta mutar una sucursal de la cual no es dueño ni manager:
```json
{
  "timestamp": "2026-11-15T17:00:00",
  "status": 403,
  "error": "Forbidden",
  "message": "You do not have permission to perform this action.",
  "path": "/api/v1/branches/3fa85f64-5717-4562-b3fc-2c963f66afa6/menus"
}
```

#### 429 Too Many Requests (Rate Limit Excedido)
```json
{
  "timestamp": "2026-11-15T17:00:00",
  "status": 429,
  "error": "Too Many Requests",
  "message": "Demasiadas solicitudes. Ha excedido el límite permitido. Por favor, intente más tarde.",
  "path": "/api/v1/auth/login"
}
```

---

## 3. Flujo de Autenticación (`/api/v1/auth`)

### 3.1 Login de Usuario
- **Ruta:** `POST /api/v1/auth/login`
- **Acceso:** Público (sujeto a Rate Limit)
- **Descripción:** Autentica al usuario contra AWS Cognito y devuelve los tokens junto con el perfil de usuario.

#### Request Body
```json
{
  "email": "usuario@ejemplo.com",
  "password": "Password123!"
}
```
| Campo | Tipo | Obligatorio | Reglas / Restricciones |
| :--- | :--- | :--- | :--- |
| `email` | `string` | **Sí** | Formato de email válido (`@Email`) |
| `password` | `string` | **Sí** | No en blanco (`@NotBlank`) |

#### Response Exitosa (200 OK)
```json
{
  "accessToken": "eyJraWQi...",
  "idToken": "eyJraWQi...",
  "refreshToken": "eyJraWQi...",
  "expiresIn": 3600,
  "tokenType": "Bearer",
  "user": {
    "id": "e6a2b890-4821-4f19-b67a-18b76c813a40",
    "name": "Juan Perez",
    "username": "juanperez",
    "email": "usuario@ejemplo.com",
    "phone": "+541112345678",
    "birthDate": "1995-05-15",
    "profilePictureUrl": "https://s3.../avatar.jpg",
    "role": "CUSTOMER",
    "brandId": null
  }
}
```

---

### 3.2 Registro de Cliente (`ROLE_CLIENTE`)
- **Ruta:** `POST /api/v1/auth/register/customer`
- **Acceso:** Público

#### Request Body
```json
{
  "name": "Juan Perez",
  "email": "juan@cliente.com",
  "password": "Password123!",
  "phone": "+541198765432",
  "birthDate": "1998-04-20"
}
```
| Campo | Tipo | Obligatorio | Reglas / Restricciones |
| :--- | :--- | :--- | :--- |
| `name` | `string` | **Sí** | `@NotBlank` |
| `email` | `string` | **Sí** | `@NotBlank`, `@Email` |
| `password` | `string` | **Sí** | `@NotBlank`, `@Size(min = 6)` |
| `phone` | `string` | No | Opcional |
| `birthDate`| `string` | No | Formato `YYYY-MM-DD` |

#### Response (201 Created)
Devuelve el objeto `UserResponseDTO` creado con `active: false` (requiere verificación de cuenta).

---

### 3.3 Registro de Dueño de Bar (`ROLE_BAR`)
- **Ruta:** `POST /api/v1/auth/register/owner`
- **Acceso:** Público

#### Request Body
```json
{
  "name": "Carlos Gomez",
  "email": "carlos@bar.com",
  "password": "Password123!",
  "phone": "+541144445555",
  "cuit": "20-33445566-9",
  "companyName": "Cervecería Patagonia SRL",
  "taxStatus": "Responsable Inscripto",
  "cbu": "0170099220000012345678",
  "idFrontUrl": "https://s3.../dni_front.jpg",
  "idBackUrl": "https://s3.../dni_back.jpg",
  "bylawsUrl": "https://s3.../estatuto.pdf"
}
```
| Campo | Tipo | Obligatorio | Reglas / Restricciones |
| :--- | :--- | :--- | :--- |
| `name` | `string` | **Sí** | `@NotBlank` |
| `email` | `string` | **Sí** | `@NotBlank`, `@Email` |
| `password` | `string` | **Sí** | `@NotBlank`, `@Size(min = 6)` |
| `cuit` | `string` | No | Formato CUIT de 11 dígitos numéricos (`20-xxxxxxxx-x` o `20xxxxxxxx9`) |
| `cbu` | `string` | No | Exactamente 22 dígitos numéricos |
| `companyName` | `string` | No | Razón Social |
| `taxStatus` | `string` | No | Condición fiscal |

#### Response (201 Created)
Devuelve el objeto `UserResponseDTO` con rol `OWNER`.

---

### 3.4 Verificación de Cuenta con Código de Cognito
- **Ruta:** `POST /api/v1/auth/verify`
- **Acceso:** Público
- **Descripción:** Valida el código numérico de 6 dígitos que AWS Cognito envía por email tras el registro.

#### Request Body
```json
{
  "email": "juan@cliente.com",
  "code": "123456"
}
```
| Campo | Tipo | Obligatorio | Reglas / Restricciones |
| :--- | :--- | :--- | :--- |
| `email` | `string` | **Sí** | `@NotBlank`, `@Email` |
| `code` | `string` | **Sí** | `@NotBlank` (código de 6 dígitos enviado por AWS) |

#### Response (200 OK)
```json
{
  "message": "Account verified successfully."
}
```

---

### 3.5 Reenvío de Código de Verificación
- **Ruta:** `POST /api/v1/auth/resend-code`
- **Acceso:** Público

#### Request Body
```json
{
  "email": "juan@cliente.com"
}
```

#### Response (200 OK)
```json
{
  "message": "Verification code resent successfully."
}
```

---

### 3.6 Recuperación de Contraseña — Olvidé mi Contraseña
- **Ruta:** `POST /api/v1/auth/forgot-password`
- **Acceso:** Público (delegado nativamente a AWS Cognito)
- **Descripción:** Dispara el envío de un código de recuperación al correo registrado. Por seguridad anti-enumeración, siempre devuelve 200 OK aunque el usuario no exista.

#### Request Body
```json
{
  "email": "usuario@ejemplo.com"
}
```
| Campo | Tipo | Obligatorio | Reglas / Restricciones |
| :--- | :--- | :--- | :--- |
| `email` | `string` | **Sí** | `@NotBlank`, `@Email` |

#### Response (200 OK)
```json
{
  "message": "If the email is registered, a password reset link has been sent."
}
```

---

### 3.7 Restablecimiento de Contraseña con Código
- **Ruta:** `POST /api/v1/auth/reset-password`
- **Acceso:** Público (delegado nativamente a AWS Cognito)
- **Descripción:** Restablece la contraseña en Cognito validando el código numérico recibido por email y el Client Secret mediante SecretHash.

#### Request Body
```json
{
  "email": "usuario@ejemplo.com",
  "code": "654321",
  "newPassword": "NuevaPasswordSegura123!"
}
```
| Campo | Tipo | Obligatorio | Reglas / Restricciones |
| :--- | :--- | :--- | :--- |
| `email` | `string` | **Sí** | `@NotBlank`, `@Email` |
| `code` | `string` | **Sí** | `@NotBlank` (código de verificación de AWS Cognito) |
| `newPassword`| `string` | **Sí** | `@NotBlank`, `@Size(min = 6)` |

#### Response (200 OK)
```json
{
  "message": "Password reset successfully."
}
```

---

### 3.8 Sincronización de Usuario Federado (Google / Social Login)
- **Ruta:** `POST /api/v1/auth/sync-federated`
- **Acceso:** Requiere Header `Authorization: Bearer <idToken>`
- **Descripción:** Cuando el frontend autentica un usuario vía Cognito Hosted UI / Google Provider, envía su JWT a este endpoint. La API registra o actualiza al usuario en la base de datos local y le asigna el rol `ROLE_CLIENTE`.

#### Response (200 OK)
Devuelve el `UserResponseDTO` correspondiente al usuario federado.

---

## 4. Flujo de Negocio Principal: Sucursales y Menús

### 4.1 Crear Sucursal (Branch)
- **Ruta:** `POST /api/v1/branches`
- **Rol requerido:** `ROLE_BAR` (`OWNER`)
- **Headers:** `Authorization: Bearer <idToken>`

#### Request Body
```json
{
  "name": "Bar Central - Sucursal Palermo",
  "capacity": 120,
  "acceptsReservations": true,
  "reservationToleranceMinutes": 15,
  "addressText": "Honduras 4900",
  "locality": "Palermo, CABA",
  "latitude": -34.5889,
  "longitude": -58.4305,
  "vibeTags": ["Cerveza Artesanal", "Terraza", "Pet Friendly"]
}
```
| Campo | Tipo | Obligatorio | Reglas / Restricciones |
| :--- | :--- | :--- | :--- |
| `name` | `string` | **Sí** | `@NotBlank` |
| `capacity` | `number` | **Sí** | `@NotNull`, `@Positive` (> 0) |
| `addressText`| `string` | **Sí** | `@NotBlank` |
| `locality` | `string` | **Sí** | `@NotBlank` |
| `acceptsReservations` | `boolean` | No | Default: `false` |
| `reservationToleranceMinutes` | `number` | No | Tolerancia en minutos |

#### Response (200 OK)
Devuelve el `BranchResponseDTO` con el `id` (UUID) generado de la sucursal.

---

### 4.2 Crear Menú en una Sucursal
- **Ruta:** `POST /api/v1/branches/{branchId}/menus`
- **Roles requeridos:** `ROLE_BAR` (`OWNER`) o `ROLE_ENCARGADO` (`MANAGER`)
- **Headers:** `Authorization: Bearer <idToken>`
- **Protección Anti-IDOR:** El backend valida en base de datos que el usuario autenticado sea el `owner` o el `manager` asignado a esa sucursal específica. Si un dueño intenta crear un menú en la sucursal de otro bar, recibirá inmediatamente un **403 Forbidden**.

#### Request Body
```json
{
  "name": "Menú Noche y Happy Hour",
  "isActive": true,
  "startTime": "18:00",
  "endTime": "02:00"
}
```
| Campo | Tipo | Obligatorio | Reglas / Restricciones |
| :--- | :--- | :--- | :--- |
| `name` | `string` | **Sí** | `@NotBlank` |
| `isActive` | `boolean` | No | Default: `true` |
| `startTime`| `string` | No | Formato `HH:mm` o `HH:mm:ss` (ej. "18:00") |
| `endTime` | `string` | No | Formato `HH:mm` o `HH:mm:ss` (ej. "02:00") |

#### Response (201 Created)
```json
{
  "id": "7b3b4a2e-4b62-4217-bf27-183e8fa91811",
  "name": "Menú Noche y Happy Hour",
  "isActive": true,
  "startTime": "18:00:00",
  "endTime": "02:00:00",
  "sections": []
}
```

---

### 4.3 Agregar Sección / Categoría a un Menú
- **Ruta:** `POST /api/v1/branches/{branchId}/menus/{menuId}/sections`
- **Roles requeridos:** `ROLE_BAR` o `ROLE_ENCARGADO` (+ Ownership)

#### Request Body
```json
{
  "name": "Cervezas Tiradas",
  "orderIndex": 1
}
```
| Campo | Tipo | Obligatorio | Reglas |
| :--- | :--- | :--- | :--- |
| `name` | `string` | **Sí** | `@NotBlank` |
| `orderIndex` | `number` | No | Orden visual en la carta |

#### Response (201 Created)
```json
{
  "id": "18f95c10-2139-441f-8e2b-2f6ba9b441a1",
  "name": "Cervezas Tiradas",
  "orderIndex": 1,
  "items": []
}
```

---

### 4.4 Listar Menús de una Sucursal (Regla de Privacidad)
- **Ruta:** `GET /api/v1/branches/{branchId}/menus`
- **Acceso:** Público / Autenticado

> [!IMPORTANT]
> **Regla de Privacidad de Menús:**
> - **Clientes y Usuarios Anónimos:** Si no se envía token o el token pertenece a un `ROLE_CLIENTE`, el backend filtra automáticamente y **solo devuelve menús con `isActive = true`**. Los menús en borrador o pausados no se exponen al público.
> - **Dueño o Encargado de la Sucursal:** Si la petición viene autenticada con las credenciales del `owner` o `manager` de la sucursal, el endpoint devuelve **todos los menús** (tanto `isActive = true` como `isActive = false`) para su administración comercial.

#### Response (200 OK)
```json
[
  {
    "id": "7b3b4a2e-4b62-4217-bf27-183e8fa91811",
    "name": "Menú Noche y Happy Hour",
    "isActive": true,
    "startTime": "18:00:00",
    "endTime": "02:00:00",
    "sections": [
      {
        "id": "18f95c10-2139-441f-8e2b-2f6ba9b441a1",
        "name": "Cervezas Tiradas",
        "orderIndex": 1,
        "items": [
          {
            "id": "99ea7b41-01b3-4f90-84a1-0cf2467d519b",
            "productId": "41dc6f31-893c-41ad-a035-236b28014522",
            "productName": "IPA Patagonia 500ml",
            "description": "Cerveza rubia con lúpulo patagónico",
            "imageUrl": "https://s3.../ipa.png",
            "price": 4500.0,
            "isActive": true,
            "isAvailable": true,
            "isOutOfStock": false,
            "averageRating": 4.8,
            "ratingsCount": 32
          }
        ]
      }
    ]
  }
]
```

---

### 4.5 Obtener Menú Actualmente Disponible (Comensales)
- **Ruta:** `GET /api/v1/branches/{branchId}/menus/current`
- **Acceso:** Público (Sin autenticación requerida)
- **Descripción:** Evalúa la hora actual y devuelve directamente el menú activo configurado para esa franja horaria. Ideal para el código QR de mesa o landing page.

#### Response (200 OK)
Devuelve el `MenuDTO` activo en ese momento o `204 No Content` si no hay ningún menú activo para el horario actual.

---

## 5. Resumen de Roles y Permisos (RBAC)

| Rol en Cognito | Rol en DB | Acciones Permitidas |
| :--- | :--- | :--- |
| `ROLE_CLIENTE` | `CUSTOMER` | Login, búsqueda pública de bares, ver menús activos, reservas, check-in por QR, dejar reseñas. |
| `ROLE_BAR` | `OWNER` | Todo lo anterior + Crear sucursales, crear marcas, crear/modificar/eliminar menús y productos de sus sucursales. |
| `ROLE_ENCARGADO` | `MANAGER` | Todo lo anterior excepto crear sucursales; puede editar y administrar los menús y stock de la sucursal que tiene asignada. |

---

## 6. Recomendaciones de Implementación en Next.js (TypeScript)

### Cliente HTTP Centralizado (Axios / Fetch)
```typescript
// lib/apiClient.ts
import axios from 'axios';

export const apiClient = axios.create({
  baseURL: process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api/v1',
  headers: {
    'Content-Type': 'application/json',
  },
});

// Interceptor para inyectar idToken de Cognito automáticamente
apiClient.interceptors.request.use((config) => {
  const token = typeof window !== 'undefined' ? localStorage.getItem('idToken') : null;
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});
```
