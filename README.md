# Music Library — API CRUD + Frontend Angular

Aplicación fullstack de **biblioteca musical** construida con **Spring Boot 3.5.3 + Angular 18.2.x**. Expone una API REST completa para gestionar Artistas, Géneros, Álbumes y Canciones, con autenticación JWT (HS256) y frontend Angular con Angular CDK Dialog.

| Componente | Tecnología | Puerto |
|---|---|---|
| Backend | Java 21 · Spring Boot 3.5.3 · H2 (local) / PostgreSQL (prod) | `8080` |
| Frontend | Angular 18.2.x · Angular CDK · Node.js 20 | `4200` |

---

## Entidades y API REST

### Modelo de datos

```
Artist ←── Album ──→ Genre
  ↑           ↑
  └─── Song ──┘ (albumId opcional)
```

| Entidad | Endpoint base | Unicidad |
|---|---|---|
| **Artist** | `/api/artists` | `name` (case-insensitive) |
| **Genre** | `/api/genres` | `name` (case-insensitive) |
| **Album** | `/api/albums` | sin restricción de título |
| **Song** | `/api/songs` | sin restricción de título |

### Operaciones disponibles

| Método | Ruta | Auth | Descripción |
|---|---|---|---|
| `GET` | `/api/{entidad}` | No | Listar todos |
| `GET` | `/api/{entidad}/{id}` | No | Obtener por ID |
| `POST` | `/api/{entidad}` | **Sí** | Crear |
| `PUT` | `/api/{entidad}/{id}` | **Sí** | Reemplazar completo |
| `DELETE` | `/api/{entidad}/{id}` | **Sí** | Eliminar (cascade service-layer) |

### Comportamiento en cascada al eliminar

- `DELETE /api/artists/{id}` → pone `artistId = null` en álbumes y canciones relacionadas, luego elimina el artista.
- `DELETE /api/genres/{id}` → pone `genreId = null` en álbumes y canciones relacionadas, luego elimina el género.
- `DELETE /api/albums/{id}` → pone `albumId = null` en canciones relacionadas, luego elimina el álbum.
- Todo en una única transacción. Sin `ON DELETE CASCADE` en base de datos.

### Códigos de respuesta

| Código | Significado |
|---|---|
| `200 OK` | GET / PUT con éxito |
| `201 Created` | POST con éxito |
| `204 No Content` | DELETE con éxito |
| `400 VALIDATION_ERROR` | Campo inválido o faltante |
| `401 UNAUTHORIZED` | JWT ausente, inválido o expirado |
| `404 NOT_FOUND` | ID no existe |
| `409 ARTIST_ALREADY_EXISTS` / `GENRE_ALREADY_EXISTS` | Nombre duplicado (CI) |
| `422 ARTIST_NOT_FOUND` / `GENRE_NOT_FOUND` / `ALBUM_NOT_FOUND` | FK referencia a entidad inexistente |

Todas las respuestas de error siguen la forma:
```json
{ "error": "ERROR_CODE", "message": "Descripción legible" }
```

---

## Requisitos previos

| Herramienta | Versión mínima | Verificar |
|---|---|---|
| Java (JDK) | 21 | `java -version` |
| Node.js | 20 LTS | `node --version` |
| npm | 10+ | `npm --version` |

> El proyecto incluye **Maven Wrapper** (`backend/mvnw.cmd`). No es necesario tener Maven instalado globalmente.
>
> Si usas [nvm](https://github.com/nvm-sh/nvm) o [nvm-windows](https://github.com/coreybutler/nvm-windows), ejecuta `nvm use` en el directorio raíz para activar automáticamente Node.js 20 (`.nvmrc`).

---

## 1. Configurar el backend

### 1.1 Crear el archivo de propiedades locales

El archivo `application-local.properties` contiene las credenciales de prueba, el secreto JWT y la configuración de base de datos. **Nunca se debe subir al repositorio** (está en `.gitignore`).

```bash
cd backend/src/main/resources
copy application-local.properties.example application-local.properties
```

Edita `application-local.properties` y ajusta los valores:

```properties
# Credenciales de prueba locales
app.local.auth.username=testuser
app.local.auth.password=TestPass123!

# Secreto JWT — mínimo 32 caracteres, generado aleatoriamente
app.jwt.secret=my-very-secret-key-for-local-dev-only-32chars
app.jwt.issuer=local-integration-test
app.jwt.expiration-seconds=3600

# Base de datos H2 en memoria (modo PostgreSQL)
spring.datasource.url=jdbc:h2:mem:musicdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=none
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration

# Consola H2 (solo local)
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

> **Nota de seguridad:** `app.jwt.secret` debe tener **mínimo 32 caracteres**.

### 1.2 Arrancar el backend

```bash
cd backend
.\mvnw.cmd spring-boot:run -D"spring-boot.run.profiles=local"
```

El backend estará disponible en `http://localhost:8080`. Flyway ejecutará automáticamente `V1__init.sql` creando las 4 tablas.

**Verificación:**
```bash
curl http://localhost:8080/api/health
# → {"status":"UP"}

curl http://localhost:8080/api/artists
# → []
```

---

## 2. Configurar el frontend

### 2.1 Instalar dependencias

```bash
cd frontend
npm install
```

Esto instala también `@angular/cdk@18.2.14` (requerido para los diálogos modales).

### 2.2 Arrancar el servidor de desarrollo

```bash
npm start
```

La aplicación estará disponible en `http://localhost:4200` y redirige automáticamente a `/artists`.

---

## 3. Uso de la aplicación

### Rutas del frontend

| Ruta | Descripción |
|---|---|
| `/artists` | Lista de artistas con CRUD completo (ruta por defecto) |
| `/genres` | Lista de géneros con CRUD completo |
| `/albums` | Lista de álbumes con CRUD completo |
| `/songs` | Lista de canciones con CRUD completo |
| `/login` | Formulario de login para obtener JWT |
| `/health` | Estado del backend |

### Flujo de autenticación

1. Accede a `/login`, introduce las credenciales y pulsa **Get Token**.
2. El JWT se almacena **en memoria** (no en localStorage ni cookies).
3. Los botones **Add**, **Edit** y **Delete** aparecen solo cuando hay token activo.
4. Si el token expira, la siguiente operación de escritura devuelve `401` y la UI muestra *"Session expired, please log in again"*.

### Formularios de entidad

Todos los formularios se abren como **modales Angular CDK Dialog**:

- **Artist**: nombre, país, año de nacimiento (mín. 1000, máx. año actual).
- **Genre**: nombre, década en formato `YYYYs` (p.ej. `1970s`; debe ser múltiplo de 10 y ≤ año actual).
- **Album**: título, artista (dropdown), año de lanzamiento, género (dropdown).
- **Song**: título, artista (dropdown), álbum (dropdown, opcional — "— None —" envía `null`), año de lanzamiento, género (dropdown).

---

## 4. Pruebas con curl

### Obtener token JWT

```bash
# bash/zsh
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/token \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"TestPass123!"}' \
  | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
```

```powershell
# PowerShell
$r = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/token" `
  -Method POST -ContentType "application/json" `
  -Body '{"username":"testuser","password":"TestPass123!"}'
$TOKEN = $r.token
```

### CRUD Artists

```bash
# Crear artista
curl -s -X POST http://localhost:8080/api/artists \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"name":"David Bowie","country":"UK","birthYear":1947}'

# Listar artistas
curl -s http://localhost:8080/api/artists

# Actualizar artista (id=1)
curl -s -X PUT http://localhost:8080/api/artists/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"name":"David Bowie","country":"United Kingdom","birthYear":1947}'

# Eliminar artista (cascade: pone artistId=null en álbumes y canciones)
curl -s -o /dev/null -w "%{http_code}" -X DELETE http://localhost:8080/api/artists/1 \
  -H "Authorization: Bearer $TOKEN"
```

### CRUD Genres

```bash
curl -s -X POST http://localhost:8080/api/genres \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"name":"Rock","decade":"1970s"}'

curl -s http://localhost:8080/api/genres
```

### CRUD Albums (requiere artistId y genreId existentes)

```bash
curl -s -X POST http://localhost:8080/api/albums \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"title":"Ziggy Stardust","artistId":1,"releaseYear":1972,"genreId":1}'

curl -s http://localhost:8080/api/albums
```

### CRUD Songs

```bash
# Con álbum
curl -s -X POST http://localhost:8080/api/songs \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"title":"Starman","artistId":1,"albumId":1,"releaseYear":1972,"genreId":1}'

# Sin álbum (albumId: null)
curl -s -X POST http://localhost:8080/api/songs \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"title":"Heroes","artistId":1,"albumId":null,"releaseYear":1977,"genreId":1}'

# Desasociar álbum vía PUT
curl -s -X PUT http://localhost:8080/api/songs/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"title":"Starman","artistId":1,"albumId":null,"releaseYear":1972,"genreId":1}'
```

### Casos de error

```bash
# 401 — sin token
curl -s -X POST http://localhost:8080/api/artists \
  -H "Content-Type: application/json" \
  -d '{"name":"Test","country":"ES","birthYear":1990}'

# 400 — año futuro
curl -s -X POST http://localhost:8080/api/artists \
  -H "Content-Type: application/json" -H "Authorization: Bearer $TOKEN" \
  -d '{"name":"Future","country":"ES","birthYear":2099}'

# 400 — década inválida (no múltiplo de 10)
curl -s -X POST http://localhost:8080/api/genres \
  -H "Content-Type: application/json" -H "Authorization: Bearer $TOKEN" \
  -d '{"name":"Odd","decade":"2023s"}'

# 409 — nombre duplicado
curl -s -X POST http://localhost:8080/api/artists \
  -H "Content-Type: application/json" -H "Authorization: Bearer $TOKEN" \
  -d '{"name":"David Bowie","country":"UK","birthYear":1947}'

# 422 — FK inexistente
curl -s -X POST http://localhost:8080/api/albums \
  -H "Content-Type: application/json" -H "Authorization: Bearer $TOKEN" \
  -d '{"title":"Test","artistId":9999,"releaseYear":2000,"genreId":1}'

# 404 — entidad no existe
curl -s http://localhost:8080/api/artists/9999
```

---

## 5. Estructura del repositorio

```
sdd2/
├── backend/                                   # Spring Boot 3.5.3
│   ├── mvnw.cmd                               # Maven Wrapper (Windows)
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/example/integrationtest/
│       │   ├── config/
│       │   │   ├── JwtProperties.java
│       │   │   ├── LocalAuthProperties.java
│       │   │   └── SecurityConfig.java        # CORS, JWT, rutas públicas
│       │   ├── controller/
│       │   │   ├── AuthController.java        # @Profile("local")
│       │   │   ├── HealthController.java
│       │   │   ├── ArtistController.java
│       │   │   ├── GenreController.java
│       │   │   ├── AlbumController.java
│       │   │   └── SongController.java
│       │   ├── dto/                           # Request + Response por entidad
│       │   ├── entity/                        # Artist, Genre, Album, Song (JPA)
│       │   ├── repository/                    # JpaRepository + JPQL @Modifying
│       │   ├── service/                       # Lógica de negocio + cascade
│       │   ├── validation/
│       │   │   ├── ValidYearNotFuture.java    # @ValidYearNotFuture (custom)
│       │   │   ├── YearNotFutureValidator.java
│       │   │   ├── ValidDecade.java           # @ValidDecade (custom)
│       │   │   └── DecadeValidator.java
│       │   ├── exception/
│       │   │   ├── EntityNotFoundException.java
│       │   │   ├── DuplicateNameException.java
│       │   │   ├── ForeignKeyNotFoundException.java
│       │   │   └── GlobalExceptionHandler.java
│       │   └── security/
│       │       └── CustomAuthenticationEntryPoint.java
│       └── resources/
│           ├── application.properties
│           ├── application-local.properties.example  # Copiar y rellenar
│           └── db/migration/
│               └── V1__init.sql               # Flyway: tablas artist, genre, album, song
│
├── frontend/                                  # Angular 18.2.x
│   ├── package.json                           # @angular/cdk@18.2.14
│   └── src/app/
│       ├── app.component.*                    # Shell con nav + router-outlet
│       ├── app.config.ts                      # provideRouter + withInterceptors
│       ├── app.routes.ts                      # Lazy-loading por entidad
│       ├── auth/
│       │   ├── auth.service.ts                # Token en memoria (BehaviorSubject)
│       │   ├── auth.interceptor.ts            # Adjunta Bearer a POST/PUT/DELETE
│       │   └── login.component.*
│       ├── models/                            # Request/Response TS interfaces
│       ├── services/                          # HTTP services por entidad
│       ├── artists/                           # ArtistListComponent + ArtistDialogComponent
│       ├── genres/                            # GenreListComponent + GenreDialogComponent
│       ├── albums/                            # AlbumListComponent + AlbumDialogComponent
│       ├── songs/                             # SongListComponent + SongDialogComponent
│       ├── health/
│       └── environments/environment.ts        # apiBaseUrl: http://localhost:8080/api
│
├── docs/
│   ├── initial-integration-test.md
│   └── personalization.md                     # Spec APROBADA v6 — Music Library CRUD
├── .gitignore
├── .nvmrc                                     # Node.js 20
└── README.md
```

---

## 6. Solución de problemas frecuentes

### El backend no arranca: "app.jwt.secret must be at least 32 characters"

El secreto en `application-local.properties` tiene menos de 32 caracteres.

### El backend arranca pero devuelve 404 en `/api/auth/token`

El perfil `local` no está activo. Incluye `-D"spring-boot.run.profiles=local"` al arrancar.

### Error de Flyway al arrancar: "Schema history table does not exist"

Flyway crea la tabla automáticamente en el primer arranque. Si aparece un error de checksum, la BD H2 es en memoria y se reinicia sola; simplemente para y vuelve a arrancar.

### Error CORS en el navegador

Verifica que el backend esté en el puerto `8080` y el frontend en `4200`. La propiedad `cors.allowed-origin` en `application.properties` controla el origen permitido (por defecto `http://localhost:4200`).

### `npm install` falla con errores de versión de Node

Ejecuta `nvm use` en el directorio raíz o instala Node.js 20 desde [nodejs.org](https://nodejs.org).

### Los dropdowns del formulario aparecen vacíos

Asegúrate de que existan artistas y géneros antes de crear álbumes o canciones. Los dropdowns se cargan al abrir el diálogo.

### El botón "Add/Edit/Delete" no aparece en las listas

El token no está activo. Accede a `/login` y obtén un token primero.
