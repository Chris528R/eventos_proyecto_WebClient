# School Events & Badges API

API REST para la **gestión de eventos estudiantiles**: catálogo de eventos, inscripciones con control de cupo, bitácora de asistencia y evidencias, reseñas y **gamificación con insignias** que se otorgan automáticamente al registrar asistencia. Autenticación con **JWT** y dos roles: `ALUMNO` y `ORGANIZADOR`.

## Tecnologías

| Componente | Versión |
|---|---|
| Java | 17 |
| Spring Boot | 4.2.0 (Spring Framework 7, Spring Security 7) |
| Autenticación | JWT HS256 (Spring Security OAuth2 Resource Server + Nimbus), contraseñas con BCrypt |
| Spring Data JPA / Hibernate | Hibernate 7 |
| Base de datos | YugabyteDB (YSQL), compatible con PostgreSQL |
| Documentación | springdoc-openapi 3.2.1 (Swagger UI) |
| Correo | Spring Mail con Gmail SMTP |
| PDF | iText Core 9 (constancia de asistencia predeterminada) |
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
├── security/        # SecurityFilterChain, JWT, CORS, 401/403 y reglas "solo lo suyo"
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
| `JWT_SECRET` | Sí | — | Clave para firmar los tokens, **mínimo 32 caracteres**. Generar con `openssl rand -base64 48` |
| `JWT_EXPIRATION_SECONDS` | No | `28800` | Vigencia del token en segundos (8 horas) |
| `PORT` | No | `8080` | Puerto HTTP (las plataformas en la nube lo inyectan) |
| `JPA_DDL_AUTO` | No | `update` | Estrategia de Hibernate para el esquema |
| `JPA_SHOW_SQL` | No | `false` | Muestra el SQL generado en el log |
| `CORS_ALLOWED_ORIGINS` | No | `http://localhost:4200` | Orígenes permitidos, separados por coma (`*` en desarrollo) |
| `MAIL_USERNAME` | No | vacío | Cuenta de Gmail remitente. Vacío = no se envían correos |
| `MAIL_PASSWORD` | No | vacío | [Contraseña de aplicación](https://myaccount.google.com/apppasswords) de Google (requiere verificación en 2 pasos) |

> Si falta `DB_URL`, la aplicación no arranca y muestra el error `'url' must start with "jdbc"`. Si falta `JWT_SECRET`, muestra `Could not resolve placeholder 'JWT_SECRET'`; si es demasiado corta, `JWT_SECRET debe tener al menos 32 caracteres`.
>
> Cambiar `JWT_SECRET` invalida todos los tokens emitidos (los usuarios deben volver a iniciar sesión).

## Ejecución local

Requisitos: JDK 17 y acceso a una base YugabyteDB o PostgreSQL.

**Linux / macOS**

```bash
export DB_URL="jdbc:postgresql://<host>:5433/yugabyte?ssl=true&sslmode=require"
export DB_USERNAME="<usuario>"
export DB_PASSWORD="<contraseña>"
export JWT_SECRET="$(openssl rand -base64 48)"
./mvnw spring-boot:run
```

**Windows (PowerShell)**

```powershell
$env:DB_URL="jdbc:postgresql://<host>:5433/yugabyte?ssl=true&sslmode=require"
$env:DB_USERNAME="<usuario>"
$env:DB_PASSWORD="<contraseña>"
$env:JWT_SECRET="<cadena aleatoria de al menos 32 caracteres>"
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

[`src/main/resources/db/seed_data.sql`](src/main/resources/db/seed_data.sql) inserta 1 organizador y 3 alumnos, 4 categorías, 4 insignias, 3 eventos publicados (con categorías e insignias), 2 inscripciones, 1 asistencia, 1 insignia otorgada y 1 reseña.

- **Usuarios de prueba:**

  | Rol | Correo | Contraseña |
  |---|---|---|
  | ORGANIZADOR | `organizador@ipn.mx` | `Organizador123` |
  | ALUMNO | `ana.martinez@alumno.ipn.mx` | `Alumno123` |
  | ALUMNO | `luis.hernandez@alumno.ipn.mx` | `Alumno123` |
  | ALUMNO | `sofia.ramirez@alumno.ipn.mx` | `Alumno123` |

  Si esos usuarios ya existían sin contraseña (seed anterior), el script se la asigna; una contraseña ya cambiada no se sobrescribe. **Cambia estas contraseñas en cualquier entorno público.**
- Es **idempotente** (`ON CONFLICT DO NOTHING` / `NOT EXISTS`): se puede ejecutar varias veces.
- No usa IDs fijos; relaciona los registros por correo y nombre para no desincronizar las secuencias de identidad.
- Spring **no** lo ejecuta automáticamente. Arranca la aplicación una vez (para crear las tablas) y luego:

```bash
ysqlsh -h <host> -p 5433 -U <usuario> -d yugabyte -f src/main/resources/db/seed_data.sql
# o con psql
psql "host=<host> port=5433 user=<usuario> dbname=yugabyte sslmode=require" -f src/main/resources/db/seed_data.sql
```

## Autenticación

1. `POST /api/v1/auth/login` (o `/auth/registro`) devuelve el token:

   ```json
   {
     "token": "eyJhbGciOiJIUzI1NiJ9...",
     "tipo": "Bearer",
     "expiraEn": 28800,
     "usuario": { "id": 1, "nombre": "Ana", "apellido": "López", "correo": "ana@alumno.ipn.mx", "rol": "ALUMNO", "fechaRegistro": "2026-12-09" }
   }
   ```

2. En cada petición protegida se envía `Authorization: Bearer <token>`.
3. Al recargar la página, el front recupera la sesión con `GET /api/v1/auth/me`.

El token lleva los claims `sub` (id del usuario), `rol` y `exp`. En **Swagger UI**, usa el botón **Authorize** y pega solo el token (sin `Bearer`).

- El registro público siempre crea `ALUMNO`. Los organizadores se crean con el seed o con `POST /usuarios` hecho por otro organizador.
- Login fallido: siempre `401 "Correo o contraseña incorrectos"`, exista o no el correo.
- En las rutas públicas el token se ignora, así que un token vencido no rompe esas pantallas.

### Permisos

"Solo lo suyo": el usuario del token debe coincidir con el de la ruta, el cuerpo o la inscripción.

| Endpoint | Sin sesión | Alumno | Organizador |
|---|---|---|---|
| `POST /auth/registro`, `POST /auth/login` | Sí | Sí | Sí |
| `GET /auth/me` | No | Sí | Sí |
| `GET /eventos`, `/categorias`, `/insignias`, `/resenas/evento/{id}` | Sí | Sí | Sí |
| `POST` `PUT` `DELETE` de eventos, categorías e insignias | No | No | Sí |
| `POST /resenas` | No | Solo lo suyo | No |
| `POST /inscripciones`, `PATCH /inscripciones/{id}/cancelar` | No | Solo lo suyo | Sí |
| `GET /inscripciones/{id}`, `GET /inscripciones/usuario/{id}` | No | Solo lo suyo | Sí |
| `GET /inscripciones/evento/{idEvento}` | No | No | Sí |
| `POST /asistencias` | No | No | Sí |
| `GET /asistencias/{idInscripcion}` | No | Solo lo suyo | Sí |
| `PUT`/`DELETE /asistencias/{idInscripcion}/constancia` | No | No | Sí |
| `GET /asistencias/{idInscripcion}/constancia[/archivo \| /predeterminada]` | No | Solo lo suyo | Sí |
| Evidencias (subir, listar, descargar, borrar) | No | Solo lo suyo | Sí |
| `GET` `PUT /usuarios/{id}`, `GET /usuarios/{id}/insignias` | No | Solo lo suyo | Sí |
| `GET /usuarios`, `POST /usuarios`, `DELETE /usuarios/{id}` | No | No | Sí |
| `POST /notificaciones/test` | No | No | Sí |

- **401:** sin token, token mal formado, con firma inválida o vencido.
- **403:** token válido pero el rol no tiene permiso, o un alumno intenta ver o cambiar algo de otro.
- En `POST /inscripciones` y `POST /resenas`, si quien llama es alumno, el `idUsuario` se toma del token y se ignora el del cuerpo. En `PUT /usuarios/{id}`, el `rol` solo lo puede cambiar un organizador.

## Endpoints

Todos los endpoints están documentados en Swagger UI. Base: `/api/v1`.

### Autenticación

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/auth/registro` | Crea una cuenta de alumno (`nombre`, `apellido`, `correo`, `password` de 8+ caracteres) y devuelve la sesión iniciada (201) |
| `POST` | `/auth/login` | `correo` y `password`; devuelve token y usuario |
| `GET` | `/auth/me` | Usuario dueño del token |

### Catálogos

| Método | Ruta | Descripción |
|---|---|---|
| `GET` `POST` | `/categorias` | Listar / crear categorías |
| `GET` `PUT` `DELETE` | `/categorias/{id}` | Obtener / actualizar / eliminar |
| `GET` `POST` | `/insignias` | Listar / crear insignias |
| `GET` `PUT` `DELETE` | `/insignias/{id}` | Obtener / actualizar / eliminar |
| `GET` `POST` | `/usuarios` | Listar / crear usuarios (`password` obligatoria, `rol` opcional) |
| `GET` `PUT` `DELETE` | `/usuarios/{id}` | Obtener / actualizar / eliminar (`password` opcional al editar) |
| `GET` | `/usuarios/{id}/insignias` | Insignias ganadas (más reciente primero) y `puntosTotales` |

### Eventos

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/eventos?categoriaId=&modalidad=&dificultad=&estado=` | Listar con filtros opcionales (se combinan con AND) |
| `POST` | `/eventos` | Crear (incluye `categoriaIds` e `insigniaIds`) |
| `GET` `PUT` `DELETE` | `/eventos/{id}` | Obtener / actualizar / eliminar |

La respuesta incluye categorías, insignias que otorga, `inscritos`, `cuposDisponibles`, `calificacionPromedio` (un decimal, `null` sin reseñas) y `totalResenas`.

### Participación

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/inscripciones` | Inscribir (`idEvento`; `idUsuario` solo si inscribe un organizador) |
| `GET` | `/inscripciones/{id}` | Obtener una inscripción |
| `PATCH` | `/inscripciones/{id}/cancelar` | Cancelar (libera el lugar) |
| `GET` | `/inscripciones/usuario/{idUsuario}` | Historial de un alumno |
| `GET` | `/inscripciones/evento/{idEvento}[?estado=CONFIRMADA]` | Pase de lista: inscritos por apellido y nombre |
| `POST` | `/asistencias` | Registrar asistencia (`idInscripcion`, `metodoVerificacion`) y otorgar insignias |
| `GET` | `/asistencias/{idInscripcion}` | Consultar asistencia |
| `PUT` | `/asistencias/{idInscripcion}/constancia` | `multipart/form-data` con `archivo` (solo PDF, máx. 10 MB). Sube la constancia de asistencia; si ya existía la reemplaza (201 nueva / 200 reemplazo) y avisa al alumno por correo |
| `GET` | `/asistencias/{idInscripcion}/constancia` | Metadatos: `generada` (true = predeterminada), `nombreArchivo`, `tamanoBytes`, `fechaSubida`, `url`. 404 si no hay asistencia |
| `GET` | `/asistencias/{idInscripcion}/constancia/archivo[?descargar=true]` | El PDF subido o, si no hay, la constancia predeterminada (inline o descarga) |
| `GET` | `/asistencias/{idInscripcion}/constancia/predeterminada[?descargar=true]` | Siempre la constancia generada por el backend (vista previa) |
| `DELETE` | `/asistencias/{idInscripcion}/constancia` | Eliminar la constancia subida; se vuelve a entregar la predeterminada |

**Constancia predeterminada.** En cuanto se registra la asistencia, el alumno ya tiene constancia: si el organizador no sube un PDF, el backend genera una con iText (A4 horizontal, logo de BitAcora, nombre del alumno, evento, fechas, duración, lugar, modalidad, método de verificación y folio `BA-<año>-<idInscripcion>`). Se genera al pedirla, así que siempre refleja los datos actuales del evento, y no se guarda en la base de datos.
| `POST` | `/resenas` | Publicar reseña (`idEvento`, `calificacion` 1–5, `comentario`) |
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
- **Reseñas:** solo alumnos con asistencia registrada en el evento (409 "Solo puedes reseñar eventos a los que asististe"), y una por usuario y evento.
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
| `401` | Sin sesión, token inválido o vencido, login incorrecto |
| `403` | El rol no tiene permiso o el recurso es de otro alumno |
| `404` | Recurso inexistente o ruta desconocida |
| `409` | Regla de negocio violada (duplicado, sin cupo, estado inválido) |
| `413` | Archivo mayor a 10 MB |
| `500` | Error no controlado (el detalle solo se registra en el log) |

## Seguridad

- API **stateless** con JWT; sin sesiones ni cookies, por eso CSRF está deshabilitado.
- Contraseñas guardadas con BCrypt; nunca se devuelven en ninguna respuesta.
- Permisos por rol en `SecurityConfig`; reglas "solo lo suyo" con `@PreAuthorize` en los controladores.
- Swagger UI y `/v3/api-docs` son públicos.
- CORS restringido a `CORS_ALLOWED_ORIGINS` (agrega ahí la URL del front desplegado).

## Pruebas

`ProyectoApplicationTests` levanta el contexto completo y necesita las variables `DB_*` y `JWT_SECRET`. Para compilar sin pruebas:

```bash
./mvnw clean package -DskipTests
```
