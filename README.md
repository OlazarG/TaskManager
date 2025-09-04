# TaskManager API - Prueba Técnica

## Descripcion
Esta es una API REST para gestionar tareas con autenticacion JWT. Esta hecha con Spring Boot 3.5.5 y Java 17.

## Arquitectura
- Backend: Spring Boot 3.5.5 + Spring Security + JPA/Hibernate
- Base de datos: PostgreSQL
- Autenticacion: JWT (JSON Web Tokens)
- Documentacion: Swagger/OpenAPI 3
- Build: Maven

## Funcionalidades Implementadas

### Ejercicio 1 - CRUD Básico
- Gestion de Tareas: CRUD completo (POST, GET, PUT, DELETE)
- Gestion de Subtareas: CRUD completo anidado en tareas
- Paginacion: Soporte completo con query params (page, limit, sortBy, order, category)
- Validaciones: Titulo obligatorio y validaciones de datos
- Codigos HTTP: Implementacion correcta de status codes

### Ejercicio 2 - Autenticacion JWT
- Login: POST /api/auth/login (username/password -> JWT token)
- Middleware: Filtro JWT que valida tokens en cada request
- Perfil: GET /api/profile (endpoint protegido)
- Usuarios en memoria: 4 usuarios de prueba
- Doble envio: Tokens via cookies (web) y payload (mobile)
- Roles: Autorizacion basada en roles (ADMIN, USER, MANAGER)

## Requisitos Previos

### Software Necesario
- Java 17 o superior
- PostgreSQL 12+ 
- Maven 3.6+ (incluido wrapper)
- Git

### Variables de Entorno
Crear archivo .env en la raiz del proyecto:
```env
# Database
DATABASE_URL=jdbc:postgresql://localhost:5432/db-task
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=admin

# JWT
JWT_SECRET=mySecretKeyForJWTTokenGenerationAndValidation2024
JWT_EXPIRATION=86400000
```

## Instalacion y Configuracion

### 1. Clonar el Repositorio
```bash
git clone https://github.com/OlazarG/TaskManager.git
cd TaskManager
```

### 2. Configurar Base de Datos
```sql
-- Conectar a PostgreSQL y crear la base de datos
CREATE DATABASE "db-task";
```

### 3. Configurar Variables de Entorno
Copiar y editar el archivo .env:
```bash
cp .env.example .env
# Editar .env con tus credenciales de base de datos
```

### 4. Instalar Dependencias y Compilar
```bash
# En Windows
.\mvnw.cmd clean install

# En Linux/Mac
./mvnw clean install
```

## Ejecutar la Aplicacion

### Como correr el proyecto
```bash
# Windows
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
.\mvnw.cmd spring-boot:run

# Linux/Mac
export JAVA_HOME=/path/to/java-17
./mvnw spring-boot:run
```

### Verificar que este funcionando
- Aplicacion: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- H2 Console: http://localhost:8080/h2-console (desarrollo)

## API Endpoints

### Autenticacion
```
POST /api/auth/login    - Login de usuario
POST /api/auth/logout   - Logout (limpia cookies)
```

### Perfil (Protegido)
```
GET /api/profile        - Informacion del usuario autenticado
GET /api/admin          - Solo para administradores
GET /api/user           - Solo para usuarios
```

### Tareas
```
POST   /api/tasks           - Crear tarea
GET    /api/tasks           - Listar tareas (con paginacion)
GET    /api/tasks/{id}      - Obtener tarea por ID
PUT    /api/tasks/{id}      - Actualizar tarea
DELETE /api/tasks/{id}      - Eliminar tarea
```

### Subtareas
```
POST   /api/tasks/{id}/subtasks           - Crear subtarea
GET    /api/tasks/{id}/subtasks           - Listar subtareas
GET    /api/tasks/{id}/subtasks/{subId}   - Obtener subtarea
PUT    /api/tasks/{id}/subtasks/{subId}   - Actualizar subtarea
DELETE /api/tasks/{id}/subtasks/{subId}   - Eliminar subtarea
```

### Query Parameters para Listados
```
?page=1&limit=10&sortBy=title&order=asc&category=work
```

## Usuarios de Prueba

### Credenciales que ya estan configuradas
```json
{
  "admin": { "password": "admin123", "roles": ["ADMIN", "USER"] },
  "user": { "password": "user123", "roles": ["USER"] },
  "manager": { "password": "manager123", "roles": ["MANAGER", "USER"] },
  "disabled": { "password": "disabled123", "enabled": false }
}
```

## Autenticacion JWT

### Ejemplo de como hacer Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "admin123"}'
```

### Como usar el Token en Requests
```bash
# Opcion 1: Header Authorization
curl -X GET http://localhost:8080/api/profile \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Opcion 2: Cookie (automatica desde navegador)
# El token se guarda automaticamente en cookie 'jwt-token'
```

## Pruebas

### Ejecutar Tests
```bash
# Windows
.\mvnw.cmd test

# Linux/Mac
./mvnw test
```

### Probar con Swagger
1. Ir a http://localhost:8080/swagger-ui/index.html
2. Usar "Authorize" para configurar JWT
3. Probar endpoints interactivamente


## Configuracion Adicional

### Profiles de Spring
```bash
# Desarrollo (por defecto)
spring.profiles.active=dev

# Produccion
spring.profiles.active=prod
```

### Logs
Los logs se muestran en consola. Para configurar niveles:
```properties
logging.level.TaskManager=DEBUG
logging.level.org.springframework.security=DEBUG
```

## Status Codes

- 200: OK - Operacion exitosa
- 201: Created - Recurso creado
- 400: Bad Request - Error en datos enviados
- 401: Unauthorized - Token invalido/faltante
- 403: Forbidden - Sin permisos suficientes
- 404: Not Found - Recurso no encontrado
- 500: Internal Server Error - Error del servidor

## Futuras Mejoras (si tuviera mas tiempo)

- Tests de integracion completos
- Cache con Redis
- Hashing de passwords con BCrypt

## Autor

Gustavo Olazar
- GitHub: @OlazarG
- Branch: feature/jwt-auth


