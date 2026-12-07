# KODAMA AI — Asistente Virtual Inteligente

Aplicación web **Full Stack** diseñada y construida para la **Escuela de Artes Marciales KODAMA** (disciplinas: **Taekwondo** y **Karate-Do**). Funciona como primer punto de contacto conversacional inteligente para prospectos, padres de familia, principiantes, adultos y alumnos activos, respaldada por un **panel administrativo seguro** con control total sobre la información institucional y el conocimiento utilizado por la inteligencia artificial.

---

## Características Principales

- **Chatbot Conversacional con IA Real (Google GenAI / Gemini)**: Personalidad marcial respetuosa, clara y orientadora, con memoria de contexto conversacional, límite de tasa por sesión/IP y degradación controlada cuando Google GenAI no esté disponible.
- **Motor RAG sobre Base de Datos MySQL**: Recuperación priorizada de **Preguntas Frecuentes (FAQs)**, **Información Institucional Configurable**, **Programas/Horarios** y **Documentos de Conocimiento**.
- **Integridad de Datos Institucionales**: Precios, horarios, promociones, direcciones, edades mínimas y canales de contacto **nunca se inventan**. Los campos no configurados se marcan explícitamente para que la IA solicite confirmación directa de la escuela.
- **Captación Ética de Prospectos (Leads)**: Consentimiento expreso obligatorio (`consentGiven = true` + marca de tiempo) y protección a menores (solicita padre/madre o tutor cuando el interesado es menor de 18 años).
- **Transferencia a Atención Humana**: Detección automática o manual de solicitudes humanas, escalado de conversación y registro en `contact_requests` para seguimiento administrativo.
- **Panel Administrativo Protegido con JWT y RBAC (`ROLE_ADMIN` y `ROLE_STAFF`)**: Métricas KPI, historial completo de conversaciones, gestión de prospectos, solicitudes de atención humana, FAQs, información escolar, programas/horarios y base de conocimiento IA.
- **Documentación Interactiva Swagger / OpenAPI 3** y configuración lista para despliegue con **Docker Compose**.

---

## Stack Tecnológico

| Capa | Tecnologías |
|---|---|
| **Frontend** | HTML5, CSS3, JavaScript Vanilla (ES6+), Fetch API, Diseño Responsive |
| **Backend** | Java 21, Spring Boot 3.4, Spring Web, Spring Data JPA, Spring Validation, Spring Security, Maven |
| **Base de Datos** | MySQL 8, Hibernate, JPA, Flyway (migraciones versionadas) |
| **Inteligencia Artificial** | Google GenAI Java SDK (integración exclusivamente en backend) + RAG ligero en MySQL |
| **Seguridad** | JWT (HMAC-SHA256), BCrypt, RBAC (`ROLE_ADMIN` / `ROLE_STAFF`), CORS configurable |
| **Pruebas** | JUnit 5, Mockito, Spring Boot Test, MockMvc, H2 (`MODE=MySQL`) |
| **Despliegue** | Dockerfile multi-stage (Java 21 JRE), Nginx reverse proxy, Docker Compose |

---

## Arquitectura

El backend sigue una arquitectura en capas bajo `com.kodama.ai`:

- `config`: Configuración de OpenAPI/Swagger, CORS, properties tipadas y bootstrap seguro de usuarios iniciales.
- `controller`: Endpoints REST delgados con validación de contratos (`@Valid`).
- `service`: Lógica de negocio, reglas de consentimiento, orquestación conversacional y transacciones.
- `ai`: Cliente Google GenAI (`GoogleGenAiClient`), constructor de prompt de sistema (`KodamaPromptBuilder`), motor de recuperación (`RagKnowledgeService`) y limitador de tasa (`RateLimiterService`).
- `repository`: 11 repositorios Spring Data JPA.
- `entity`: 11 entidades relacionales normalizadas (`roles`, `users`, `conversations`, `messages`, `leads`, `faqs`, `school_information`, `programs`, `schedules`, `knowledge_documents`, `contact_requests`).
- `dto` & `mapper`: Contratos inmutables de solicitud/respuesta desacoplados del modelo JPA.
- `security`: Filtros JWT stateless, `BCryptPasswordEncoder` y autorización por roles.
- `exception`: Manejador centralizado (`@RestControllerAdvice`).

Consulta el detalle completo y diagramas en [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

---

## Requisitos de Instalación

- **Java JDK 21** (`java -version`)
- **MySQL 8.0** (o **Docker & Docker Compose** para levantar todo con un comando)
- **Clave API de Google GenAI** (`GOOGLE_API_KEY`) — opcional para pruebas locales; sin clave, el sistema opera en modo guiado con degradación controlada y atención humana.
- **Maven 3.9+** (o el wrapper incluido `./mvnw` / `mvnw.cmd`).

---

## Configuración de Variables de Entorno

1. Copia el archivo de ejemplo en la raíz del proyecto:
   ```bash
   cp .env.example .env
   ```
2. Edita `.env` con tus credenciales locales o de producción (**nunca subas `.env` ni tu `GOOGLE_API_KEY` a GitHub**):

| Variable | Descripción | Valor ejemplo |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | Perfil activo (`dev` o `prod`) | `dev` |
| `DB_HOST` / `DB_PORT` / `DB_NAME` | Conexión a MySQL 8 | `localhost` / `3306` / `kodama_ai` |
| `DB_USERNAME` / `DB_PASSWORD` | Credenciales de base de datos | `kodama_user` / `...` |
| `JWT_SECRET` | Secreto HMAC-SHA256 (>= 64 caracteres en prod) | *(clave aleatoria segura)* |
| `GOOGLE_API_KEY` | API Key oficial de Google GenAI (solo backend) | *(clave de Google AI Studio)* |
| `GOOGLE_GENAI_MODEL` | Modelo Gemini a utilizar | `gemini-3.5-flash-lite` |
| `GOOGLE_GENAI_MAX_OUTPUT_TOKENS` | Tope de tokens de salida por respuesta | `500` |
| `KODAMA_CHAT_RATE_LIMIT_PER_MINUTE` | Límite de mensajes por minuto por sesión/IP | `20` |
| `CORS_ALLOWED_ORIGINS` | Orígenes frontend permitidos separados por coma | `http://localhost:5500,http://localhost:3000` |

---

## Configuración de MySQL 8 (Ejecución Local sin Docker)

Crea el usuario y la base de datos en MySQL 8 (las tablas y datos base los aplica **Flyway** automáticamente al iniciar Spring Boot):

```sql
CREATE DATABASE IF NOT EXISTS kodama_ai
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'kodama_user'@'localhost' IDENTIFIED BY 'kodama_dev_password';
GRANT ALL PRIVILEGES ON kodama_ai.* TO 'kodama_user'@'localhost';
FLUSH PRIVILEGES;
```

---

## Ejecución del Proyecto

### Opción A: Docker Compose (Recomendada — MySQL 8 + Backend + Frontend Nginx)

```bash
cp .env.example .env
# Configura tu GOOGLE_API_KEY y contraseñas seguras en .env
docker compose up --build
```

- **Chatbot KODAMA AI**: `http://localhost:3000`
- **Panel Administrativo**: `http://localhost:3000/admin.html`
- **Swagger / OpenAPI**: `http://localhost:8080/swagger-ui.html`

### Opción B: Ejecución Local (Desarrollo)

#### 1. Ejecutar el Backend (Spring Boot)
```bash
cd backend
# En Windows (PowerShell):
$env:GOOGLE_API_KEY="tu-clave-de-google"
.\mvnw.cmd spring-boot:run

# En Linux / macOS:
export GOOGLE_API_KEY="tu-clave-de-google"
./mvnw spring-boot:run
```
El backend iniciará en `http://localhost:8080`.
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

#### 2. Ejecutar el Frontend (HTML5 / CSS3 / JS Vanilla)
Sirve la carpeta `frontend/` con cualquier servidor estático local (por ejemplo VS Code Live Server en `:5500`, Python o Node):
```bash
cd frontend
python -m http.server 8000
```
Luego abre:
- **Chatbot**: `http://localhost:8000/index.html`
- **Panel Administrativo**: `http://localhost:8000/admin.html`

> `frontend/js/api.js` detecta automáticamente puertos de desarrollo local (`5500`, `8000`, `5173`) y apunta a `http://localhost:8080`. En Docker/Nginx utiliza rutas relativas `/api/...`.

---

## Credenciales Iniciales de Desarrollo

Al arrancar por primera vez, `AdminBootstrapRunner` crea las cuentas iniciales (cifradas con **BCrypt**) únicamente si no existen en la tabla `users`, leyendo las variables de entorno configuradas en `.env`:

| Rol | Usuario por defecto | Contraseña de desarrollo (`application.yml`) | Permisos |
|---|---|---|---|
| `ROLE_ADMIN` | `admin` | `KodamaAdmin2026!` | Control total (incluye configuración escolar, programas/horarios, base IA y eliminaciones) |
| `ROLE_STAFF` | `staff` | `KodamaStaff2026!` | Consulta de dashboard, conversaciones, seguimiento de prospectos/contactos y edición de FAQs |

> **Importante para producción**: Sobrescribe siempre `KODAMA_ADMIN_PASSWORD`, `KODAMA_STAFF_PASSWORD` y `JWT_SECRET` mediante variables de entorno antes de desplegar.

---

## Endpoints REST Principales

### Públicos (Chatbot y Consulta)
| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/health` | Estado del backend y disponibilidad de Google GenAI |
| `POST` | `/api/chat/message` | Enviar mensaje al asistente KODAMA AI (RAG + Google GenAI + fallback) |
| `GET` | `/api/chat/conversations/{id}` | Detalle de una conversación |
| `GET` | `/api/chat/conversations/{id}/messages` | Mensajes de una conversación |
| `POST` | `/api/chat/contact-requests` | Registrar solicitud de atención humana |
| `POST` | `/api/leads` | Registrar prospecto (requiere `consentGiven: true`) |
| `GET` | `/api/faqs` | Listar preguntas frecuentes activas |
| `GET` | `/api/school/info` | Listar bloques configurados de información de KODAMA |
| `GET` | `/api/programs` | Listar programas activos con sus horarios vigentes |

### Autenticación y Panel Administrativo (Bearer JWT)
| Método | Ruta | Roles | Descripción |
|---|---|---|---|
| `POST` | `/api/auth/login` | Público | Iniciar sesión y obtener JWT |
| `GET` | `/api/auth/me` | Autenticado | Perfil del usuario actual |
| `GET` | `/api/admin/dashboard` | `ADMIN`, `STAFF` | Métricas KPI y actividad reciente |
| `GET` / `PUT` | `/api/admin/conversations/**` | `ADMIN`, `STAFF` | Historial, transcripciones y estado |
| `GET` / `PUT` / `DELETE` | `/api/admin/leads/**` | `ADMIN`, `STAFF` (`DELETE` solo `ADMIN`) | Gestión de prospectos |
| `GET` / `PUT` | `/api/admin/contact-requests/**` | `ADMIN`, `STAFF` | Seguimiento de atención humana |
| `GET` / `POST` / `PUT` / `DELETE` | `/api/admin/faqs/**` | `ADMIN`, `STAFF` (`DELETE` solo `ADMIN`) | Administración de FAQs |
| `GET` / `PUT` | `/api/admin/school/info` | `ADMIN`, `STAFF` (`PUT` solo `ADMIN`) | Configuración institucional |
| `GET` / `POST` / `PUT` / `DELETE` | `/api/admin/programs/**` y `/api/admin/schedules/**` | `ADMIN` (escritura) / `STAFF` (lectura) | Programas y horarios |
| `GET` / `POST` / `PUT` / `DELETE` | `/api/admin/knowledge/**` | `ADMIN` (escritura) / `STAFF` (lectura) | Documentos RAG de la IA |

---

## Ejecución de Pruebas Automatizadas

Las pruebas ejecutan JUnit 5, Mockito, Spring Security Test, MockMvc y las migraciones Flyway `V1` y `V2` sobre una base en memoria H2 en modo MySQL (`profile=test`), sin requerir MySQL ni API Key activa:

```bash
cd backend
# Windows:
.\mvnw.cmd test

# Linux / macOS:
./mvnw test
```

Incluye verificación explícita de:
- Validación de esquema Hibernate contra migraciones Flyway (11 tablas).
- Motor RAG y marcado `[NO CONFIGURADO]` para evitar invención de datos.
- Registro de prospectos (consentimiento obligatorio y tutela para menores).
- Flujo de chat con Google GenAI real (mockeado en unitarios) y **funcionamiento controlado cuando Google GenAI no está disponible**, ofreciendo atención humana.
- Autenticación JWT y autorización diferenciada `ROLE_ADMIN` vs `ROLE_STAFF`.

---

## Estructura del Proyecto

```text
Kodama AI/
├── .env.example
├── .gitignore
├── docker-compose.yml
├── README.md
├── docs/
│   └── ARCHITECTURE.md
├── backend/
│   ├── Dockerfile
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd
│   └── src/
│       ├── main/java/com/kodama/ai/
│       │   ├── ai/
│       │   ├── config/
│       │   ├── controller/
│       │   ├── dto/
│       │   ├── entity/
│       │   ├── exception/
│       │   ├── mapper/
│       │   ├── repository/
│       │   ├── security/
│       │   ├── service/
│       │   └── util/
│       ├── main/resources/
│       │   ├── application.yml
│       │   ├── application-dev.yml
│       │   ├── application-prod.yml
│       │   └── db/migration/
│       │       ├── V1__create_schema.sql
│       │       └── V2__seed_initial_data.sql
│       └── test/
└── frontend/
    ├── Dockerfile
    ├── nginx.conf
    ├── index.html
    ├── admin.html
    ├── css/
    │   ├── styles.css
    │   ├── chat.css
    │   └── admin.css
    ├── js/
    │   ├── api.js
    │   ├── auth.js
    │   ├── chat.js
    │   └── admin.js
    └── assets/
        ├── images/
        │   └── logo-placeholder.svg
        └── icons/
            └── kodama-avatar.svg
```

---

## Personalización del Logotipo Oficial

Este proyecto **no inventa un logotipo oficial**. Para incorporar la identidad original de la escuela, reemplaza `frontend/assets/images/logo-placeholder.svg` con el archivo del logotipo oficial de KODAMA (SVG o PNG transparente) manteniendo proporciones horizontales.
# KodamaAI
