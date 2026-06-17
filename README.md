# Initial Stack Integration Test

Aplicación mínima de validación end-to-end del stack **Spring Boot 3.5.3 + Angular 18.2.x** con autenticación JWT (HS256).

| Componente | Tecnología | Puerto |
|---|---|---|
| Backend | Java 21 · Spring Boot 3.5.3 | `8080` |
| Frontend | Angular 18.2.x · Node.js 20 | `4200` |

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

El archivo `application-local.properties` contiene las credenciales de prueba y el secreto JWT. **Nunca se debe subir al repositorio** (está en `.gitignore`).

```bash
cd backend/src/main/resources
copy application-local.properties.example application-local.properties
```

Edita `application-local.properties` y reemplaza los valores:

```properties
# Credenciales de prueba locales
app.local.auth.username=testuser
app.local.auth.password=TestPass123!

# Secreto JWT — mínimo 32 caracteres, generado aleatoriamente
# Ejemplo de generación (PowerShell):
#   -join ((65..90)+(97..122)+(48..57) | Get-Random -Count 40 | ForEach-Object {[char]$_})
app.jwt.secret=my-very-secret-key-for-local-dev-only-32chars
app.jwt.issuer=local-integration-test
app.jwt.expiration-seconds=3600
```

> **Nota de seguridad:** `app.jwt.secret` debe tener **mínimo 32 caracteres**. La aplicación falla al arrancar si no se cumple esta validación.

### 1.2 Arrancar el backend

```bash
cd backend
.\mvnw.cmd spring-boot:run -D"spring-boot.run.profiles=local"
```

El backend estará disponible en `http://localhost:8080`.

**Verificación rápida:**
```
POST http://localhost:8080/api/auth/token
Content-Type: application/json

{ "username": "testuser", "password": "TestPass123!" }
```
Respuesta esperada `200 OK`:
```json
{ "token": "<jwt>", "expiresIn": 3600 }
```

---

## 2. Configurar el frontend

### 2.1 Instalar dependencias

```bash
cd frontend
npm install
```

### 2.2 Arrancar el servidor de desarrollo

```bash
npm start
```

La aplicación estará disponible en `http://localhost:4200`.

---

## 3. Flujo de prueba manual

Con ambos servidores en marcha, abre `http://localhost:4200` en el navegador.

### Sección 1 — Obtener token

1. Introduce `testuser` en el campo **Username**.
2. Introduce `TestPass123!` en el campo **Password**.
3. Haz clic en **Get Token**.
4. Si las credenciales son correctas, el JWT aparece en el área de salida (`token-output`) y se auto-rellena en la Sección 2.

### Sección 2 — Health Check

1. El campo **Bearer Token** ya estará relleno si el login tuvo éxito.
2. Haz clic en **Check Health**.
3. Resultado esperado en `response-display`:
   ```json
   {
     "status": "UP"
   }
   ```
   Y en `status-indicator`: `200 OK`.

### Escenarios de error para verificar

| Acción | Resultado esperado |
|---|---|
| Login con credenciales incorrectas | `section1-error`: `"Invalid credentials. Please check your username and password."` |
| Login con campos vacíos | Botón "Get Token" deshabilitado |
| Health Check sin token | Botón "Check Health" deshabilitado |
| Health Check con token inválido/expirado | `section2-error`: `"Authentication failed: invalid or expired token."` · `status-indicator`: `401 Unauthorized` |
| Health Check con backend apagado | `section2-error`: `"Connection error: could not reach the backend."` |

---

## 4. Pruebas con curl / Postman

### Obtener token

```bash
curl -s -X POST http://localhost:8080/api/auth/token \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"TestPass123!"}' | python -m json.tool
```

### Health Check con token válido

```bash
# Guarda el token en una variable
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/token \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"TestPass123!"}' \
  | python -m json.tool | grep '"token"' | cut -d'"' -f4)

curl -s http://localhost:8080/api/health \
  -H "Authorization: Bearer $TOKEN" | python -m json.tool
```

**En PowerShell:**
```powershell
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/token" `
  -Method POST `
  -ContentType "application/json" `
  -Body '{"username":"testuser","password":"TestPass123!"}'

$token = $response.token

Invoke-RestMethod -Uri "http://localhost:8080/api/health" `
  -Headers @{ Authorization = "Bearer $token" }
```

### Health Check sin token (401 esperado)

```bash
curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/api/health
# → 401
```

### Validación CORS (preflight)

```bash
curl -s -X OPTIONS http://localhost:8080/api/health \
  -H "Origin: http://localhost:4200" \
  -H "Access-Control-Request-Method: GET" \
  -H "Access-Control-Request-Headers: Authorization" \
  -D - -o /dev/null
```

Cabeceras esperadas en la respuesta:
```
Access-Control-Allow-Origin: http://localhost:4200
Access-Control-Allow-Methods: GET, POST, OPTIONS
Access-Control-Allow-Headers: Authorization, Content-Type
Access-Control-Max-Age: 3600
```

---

## 5. Estructura del repositorio

```
sdd2/
├── backend/                          # Spring Boot 3.5.3
│   ├── mvnw.cmd                      # Maven Wrapper (Windows)
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/example/integrationtest/
│       │   ├── IntegrationTestApplication.java
│       │   ├── config/
│       │   │   ├── JwtProperties.java
│       │   │   ├── LocalAuthProperties.java
│       │   │   └── SecurityConfig.java
│       │   ├── controller/
│       │   │   ├── AuthController.java     # @Profile("local")
│       │   │   └── HealthController.java
│       │   ├── dto/
│       │   │   ├── TokenRequest.java
│       │   │   ├── TokenResponse.java
│       │   │   ├── ErrorResponse.java
│       │   │   └── HealthResponse.java
│       │   ├── exception/
│       │   │   └── GlobalExceptionHandler.java
│       │   └── security/
│       │       └── CustomAuthenticationEntryPoint.java
│       └── resources/
│           ├── application.properties
│           └── application-local.properties.example   # Plantilla — copiar y rellenar
│
├── frontend/                         # Angular 18.2.x
│   ├── package.json
│   ├── angular.json
│   ├── tsconfig.json
│   └── src/
│       ├── main.ts
│       ├── environments/environment.ts
│       └── app/
│           ├── app.config.ts         # provideHttpClient()
│           ├── app.component.*
│           ├── auth/
│           │   ├── auth.service.ts   # Token en memoria (BehaviorSubject)
│           │   └── login.component.*
│           └── health/
│               └── health.component.*
│
├── docs/
│   └── initial-integration-test.md  # Spec aprobada v5
├── .gitignore                        # Excluye application-local.properties
├── .nvmrc                            # Node.js 20
└── README.md                         # Este archivo
```

---

## 6. Solución de problemas frecuentes

### El backend no arranca: "app.jwt.secret must be at least 32 characters"

El secreto configurado en `application-local.properties` tiene menos de 32 caracteres. Usa un valor más largo.

### El backend arranca pero devuelve 404 en `/api/auth/token`

El perfil `local` no está activo. Asegúrate de incluir `-D"spring-boot.run.profiles=local"` al arrancar.

### Error CORS en el navegador

Verifica que el backend esté corriendo en el puerto `8080` y el frontend en `4200`. Cualquier otro puerto no está en la lista CORS permitida.

### `npm install` falla con errores de versión de Node

Ejecuta `nvm use` en el directorio raíz para activar Node.js 20, o instálalo manualmente desde [nodejs.org](https://nodejs.org).

### El botón "Get Token" permanece deshabilitado

Ambos campos (username y password) deben tener contenido no vacío y sin espacios en blanco únicamente.

### El botón "Check Health" permanece deshabilitado

El campo **Bearer Token** está vacío o contiene solo espacios. Realiza un login exitoso primero o pega manualmente un JWT válido.
