# School Events & Badges API

API REST para la **gestión de eventos estudiantiles**: catálogo de eventos, inscripciones con control de cupo, bitácora de asistencia y evidencias, reseñas y **gamificación con insignias** que se otorgan automáticamente al registrar asistencia.

## Tecnologías

| Componente | Versión |
|---|---|
| Java | 17 |
| Spring Boot | 4.2.0 (Spring Framework 7, Spring Security 7) |
| Spring Data JPA / Hibernate | Hibernate 7 |
| Base de datos | YugabyteDB (YSQL), compatible con PostgreSQL |
| Documentación | springdoc-openapi 3.2.1 (Swagger UI) |
| Correo | Spring Mail con Gmail SMTP |
| Otros | Bean Validation, Lombok, Docker |

## Estructura del proyecto

```
src/main/java/mx/ipn/com
├── config/          # OpenAPI (Swagger)
├── controller/      # Controladores REST (/api/v1/...)
├── dto/             # DTOs de entrada/salida (records con validaciones)
├── exception/       # Excepciones de negocio y manejador global de errores
├── model/           # Entidades JPA y enums
├── repository/      # Repositorios Spring Data (+ spec/ para filtros dinámicos)
├── security/        # SecurityFilterChain y CORS
├── service/         # Interfaces de servicio
│   └── impl/        # Implementaciones con la lógica de negocio
└── util/            # Utilidades (p. ej. acciones después del commit)

src/main/resources
├── application.properties
└── db/seed_data.sql # Datos de prueba (se ejecuta manualmente)
```

## Variables de entorno

La aplicación no contiene credenciales: toda la configuración sensible se toma de variables de entorno. Hay una plantilla en [`.env.example`](.env.example).

| Variable | Obligatoria | Valor por defecto | Descripción |
|---|---|---|---|
| `DB_URL` | Sí | — | URL JDBC, p. ej. `jdbc:postgresql://<host>:5433/yugabyte?ssl=true&sslmode=require` |
| `DB_USERNAME` | Sí | — | Usuario de la base de datos |
| `DB_PASSWORD` | Sí | — | Contraseña de la base de datos |
| `PORT` | No | `8080` | Puerto HTTP (las plataformas en la nube lo inyectan) |
| `JPA_DDL_AUTO` | No | `update` | Estrategia de Hibernate para el esquema |
| `JPA_SHOW_SQL` | No | `false` | Muestra el SQL generado en el log |
| `CORS_ALLOWED_ORIGINS` | No | `http://localhost:4200` | Orígenes permitidos, separados por coma (`*` en desarrollo) |
| `MAIL_USERNAME` | No | vacío | Cuenta de Gmail remitente. Vacío = no se envían correos |
| `MAIL_PASSWORD` | No | vacío | [Contraseña de aplicación](https://myaccount.google.com/apppasswords) de Google (requiere verificación en 2 pasos) |

> Si falta `DB_URL`, la aplicación no arranca y muestra el error `'url' must start with "jdbc"`.

## Ejecución local

Requisitos: JDK 17 y acceso a una base YugabyteDB o PostgreSQL.

**Linux / macOS**

```bash
export DB_URL="jdbc:postgresql://<host>:5433/yugabyte?ssl=true&sslmode=require"
export DB_USERNAME="<usuario>"
export DB_PASSWORD="<contraseña>"
./mvnw spring-boot:run
```

**Windows (PowerShell)**

```powershell
$env:DB_URL="jdbc:postgresql://<host>:5433/yugabyte?ssl=true&sslmode=require"
$env:DB_USERNAME="<usuario>"
$env:DB_PASSWORD="<contraseña>"
.\mvnw.cmd spring-boot:run
```

En IntelliJ / VS Code, define las mismas variables en la configuración de ejecución.

Al arrancar, Hibernate crea o actualiza las tablas (`JPA_DDL_AUTO=update`).

- API: http://localhost:8080/api/v1
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

## Ejecución con Docker

El `Dockerfile` es multi-etapa: compila con Maven + JDK 17 y ejecuta con `eclipse-temurin:17-jre-alpine` como usuario sin privilegios.

```bash
cp .env.example .env          # llena los valores; .env está en .gitignore
docker build -t school-events-api .
docker run --env-file .env -p 8080:8080 school-events-api
```

Para desplegar en la nube (Render, Railway, Cloud Run, etc.), configura las variables de la tabla anterior en la plataforma. La aplicación respeta `PORT` y los encabezados `X-Forwarded-*` del balanceador, por lo que Swagger genera URLs `https` correctas.

## Datos de prueba

[`src/main/resources/db/seed_data.sql`](src/main/resources/db/seed_data.sql) inserta 3 usuarios, 4 categorías, 4 insignias, 3 eventos publicados (con categorías e insignias), 2 inscripciones, 1 asistencia, 1 insignia otorgada y 1 reseña.

- Es **idempotente** (`ON CONFLICT DO NOTHING` / `NOT EXISTS`): se puede ejecutar varias veces.
- No usa IDs fijos; relaciona los registros por correo y nombre para no desincronizar las secuencias de identidad.
- Spring **no** lo ejecuta automáticamente. Arranca la aplicación una vez (para crear las tablas) y luego:

```bash
ysqlsh -h <host> -p 5433 -U <usuario> -d yugabyte -f src/main/resources/db/seed_data.sql
# o con psql
psql "host=<host> port=5433 user=<usuario> dbname=yugabyte sslmode=require" -f src/main/resources/db/seed_data.sql
```

## Endpoints

Todos los endpoints están documentados en Swagger UI. Base: `/api/v1`.

### Catálogos

| Método | Ruta | Descripción |
|---|---|---|
| `GET` `POST` | `/categorias` | Listar / crear categorías |
| `GET` `PUT` `DELETE` | `/categorias/{id}` | Obtener / actualizar / eliminar |
| `GET` `POST` | `/insignias` | Listar / crear insignias |
| `GET` `PUT` `DELETE` | `/insignias/{id}` | Obtener / actualizar / eliminar |
| `GET` `POST` | `/usuarios` | Listar / crear usuarios |
| `GET` `PUT` `DELETE` | `/usuarios/{id}` | Obtener / actualizar / eliminar |

### Eventos

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/eventos?categoriaId=&modalidad=&dificultad=&estado=` | Listar con filtros opcionales (se combinan con AND) |
| `POST` | `/eventos` | Crear (incluye `categoriaIds` e `insigniaIds`) |
| `GET` `PUT` `DELETE` | `/eventos/{id}` | Obtener / actualizar / eliminar |

La respuesta incluye categorías, insignias que otorga, `inscritos` y `cuposDisponibles`.

### Participación

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/inscripciones` | Inscribir (`idUsuario`, `idEvento`) |
| `GET` | `/inscripciones/{id}` | Obtener una inscripción |
| `PATCH` | `/inscripciones/{id}/cancelar` | Cancelar (libera el lugar) |
| `GET` | `/inscripciones/usuario/{idUsuario}` | Historial de un alumno |
| `POST` | `/asistencias` | Registrar asistencia (`idInscripcion`, `metodoVerificacion`) y otorgar insignias |
| `GET` | `/asistencias/{idInscripcion}` | Consultar asistencia |
| `POST` | `/resenas` | Publicar reseña (`calificacion` 1–5, `comentario`) |
| `GET` | `/resenas/evento/{idEvento}` | Reseñas de un evento |

### Evidencias (archivos en la base de datos)

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/evidencias` | `multipart/form-data`: `idInscripcion`, `tipo`, `descripcion`, `archivo` (máx. 10 MB) |
| `GET` | `/evidencias/inscripcion/{idInscripcion}` | Metadatos de las evidencias (sin el binario) |
| `GET` | `/evidencias/{id}/archivo[?descargar=true]` | Descarga o visualización del archivo |
| `DELETE` | `/evidencias/{id}` | Eliminar |

Los archivos se guardan como `BYTEA` en la tabla `evidencia`. PDF, imágenes y video se muestran en el navegador; otros tipos (HTML, SVG, etc.) se fuerzan como descarga por seguridad.

### Notificaciones

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/notificaciones/test` | Envía un correo de prueba (`{"destino": "..."}`). 503 si el correo no está configurado, 502 si Gmail rechaza el envío |

## Reglas de negocio

- **Unicidad:** correo de usuario y nombre de categoría/insignia no se repiten (sin distinguir mayúsculas).
- **Inscripción:** el usuario y el evento deben existir; el evento no debe estar `CANCELADO` ni `FINALIZADO`; el alumno no puede tener otra inscripción activa al mismo evento y debe haber cupo. Se crea como `CONFIRMADA`. Si el alumno había cancelado, su inscripción se **reactiva** en lugar de duplicarse.
- **Cupo:** cuentan como ocupadas las inscripciones que no están `CANCELADA`. Un bloqueo pesimista sobre el evento evita rebasar el cupo con inscripciones simultáneas. No se puede bajar el cupo por debajo de los lugares ocupados.
- **Asistencia:** solo para inscripciones `CONFIRMADA` y una sola vez por inscripción. Una inscripción con asistencia ya no se puede cancelar.
- **Gamificación:** al registrar la asistencia se otorgan las insignias del evento que el alumno aún no tiene; la respuesta lista las nuevas.
- **Reseñas:** una por usuario y evento.
- **Evidencias:** el archivo no puede estar vacío y la inscripción no puede estar `CANCELADA`.
- **Eliminación:** no se puede borrar una categoría o insignia en uso. Borrar un usuario o un evento elimina en cascada sus inscripciones, asistencias, evidencias y reseñas.

## Correos

Se envían de forma asíncrona y **solo después de que la transacción se confirma**:

- Confirmación de inscripción (fecha, lugar y modalidad del evento).
- Felicitación con las insignias nuevas tras registrar asistencia.

Si `MAIL_USERNAME` está vacío, el correo se omite con un aviso en el log y la operación continúa normalmente. Un fallo de SMTP nunca interrumpe la operación.

## Formato de errores

Todas las respuestas de error tienen la misma forma:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "La solicitud contiene datos inválidos",
  "timestamp": "2026-12-01T13:57:32.047",
  "validationErrors": { "nombre": "El nombre es obligatorio" }
}
```

| Código | Cuándo |
|---|---|
| `400` | Validación fallida, JSON mal formado, parámetro inválido, archivo vacío |
| `404` | Recurso inexistente o ruta desconocida |
| `409` | Regla de negocio violada (duplicado, sin cupo, estado inválido) |
| `413` | Archivo mayor a 10 MB |
| `500` | Error no controlado (el detalle solo se registra en el log) |

## Seguridad

Configuración actual (fase de desarrollo):

- API **stateless**, sin sesiones, con CSRF deshabilitado.
- Acceso público a Swagger y, **temporalmente**, a `/api/**`. Cualquier otra ruta requiere autenticación.
- CORS restringido a `CORS_ALLOWED_ORIGINS`.

> **Pendiente:** proteger `/api/**` con JWT. Mientras tanto, `/api/v1/notificaciones/test` permite a cualquiera enviar correos desde la cuenta configurada.

## Pruebas

`ProyectoApplicationTests` levanta el contexto completo y necesita las variables `DB_*`. Para compilar sin pruebas:

```bash
./mvnw clean package -DskipTests
```
