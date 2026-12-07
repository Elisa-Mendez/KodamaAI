# Arquitectura Técnica — KODAMA AI

Consulta este documento para comprender el diseño de **KODAMA AI**, asistente virtual inteligente para la **Escuela de Artes Marciales KODAMA**.

## 1. Arquitectura General

- **Frontend**: HTML5, CSS3 y JavaScript Vanilla modular (`api.js`, `auth.js`, `chat.js`, `admin.js`) comunicándose vía Fetch API con el backend REST.
- **Backend**: Java 21 + Spring Boot 3 organizado en capas (`config`, `controller`, `service`, `repository`, `entity`, `dto`, `mapper`, `security`, `exception`, `ai`, `util`).
- **Persistencia**: MySQL 8 gestionado con Hibernate/JPA y migraciones versionadas con Flyway (`V1__create_schema.sql`, `V2__seed_initial_data.sql`).
- **Inteligencia Artificial**: Servicio independiente en backend (`OpenAiClient` + `RagKnowledgeService` + `KodamaPromptBuilder`) con recuperación de contexto (RAG) priorizando FAQs y datos oficiales configurables, limitador de tasa y degradación controlada ante fallos.
- **Seguridad**: Spring Security stateless con JWT (HMAC-SHA256), contraseñas cifradas con BCrypt, roles `ROLE_ADMIN` y `ROLE_STAFF`, validación de entradas y protección de datos personales.

## 2. Reglas de Datos e Integridad Institucional

1. Ningún precio, horario real, promoción, dirección o teléfono se inventa.
2. La tabla `school_information` posee el indicador `is_configured`: cuando es `false`, la IA indica explícitamente que requiere confirmación directa de la escuela.
3. Los prospectos (`leads`) exigen consentimiento explícito (`consent_given = true`) antes de persistirse.
4. En solicitudes relacionadas con menores de edad, se orienta al padre o tutor y se evita pedir datos innecesarios del menor.

## 3. Tablas de Base de Datos

1. `roles` — Catálogo de roles (`ROLE_ADMIN`, `ROLE_STAFF`).
2. `users` — Usuarios administrativos con contraseña BCrypt.
3. `conversations` — Sesiones de chat, estado (`ACTIVE`, `ESCALATED`, `CLOSED`) y bandera de atención humana.
4. `messages` — Mensajes de usuario/asistente, tokens consumidos y marca de generación IA.
5. `leads` — Prospectos captados con consentimiento registrado y estado de seguimiento.
6. `faqs` — Preguntas frecuentes administrables (fuente prioritaria de RAG).
7. `school_information` — Bloques configurables de información institucional.
8. `programs` — Disciplinas y programas (Taekwondo, Karate-Do).
9. `schedules` — Horarios y modalidades vinculados a programas.
10. `knowledge_documents` — Documentos de conocimiento adicional para RAG.
11. `contact_requests` — Solicitudes de transferencia a atención humana.
