# Práctica: Gestión de Empleados (RH)

API de gestión de empleados basada en una arquitectura de microservicios
con **Spring Boot 2.7**, autenticación mediante **JWT firmado con RSA Simple**
y despliegue local con **Docker Compose**.

El sistema permite crear, consultar, actualizar, eliminar y buscar
empleados mediante una API protegida. Las operaciones sobre empleados
requieren un usuario autenticado con el rol `RH_USER`.

------------------------------------------------------------------------

## Descripción de la solución

El proyecto está compuesto por cuatro servicios principales:

1.  **Identity Server:** autentica las credenciales y emite tokens JWT
    firmados con una llave privada RSA.
2.  **API Gateway:** funciona como punto de entrada, enruta las
    solicitudes y valida los tokens recibidos.
3.  **Backend Gestión RH:** expone la API de empleados, valida los JWT y
    aplica las reglas de autorización.
4.  **MySQL:** almacena la información de los empleados.

El Gateway y el backend validan los tokens utilizando la llave pública
publicada por el Identity Server mediante un endpoint JWKS. La
validación criptográfica se realiza localmente, sin solicitar al
Identity Server que valide cada petición.

## Arquitectura y responsabilidades

La solución separa las responsabilidades de autenticación, acceso a la
API y persistencia:

| Componente         | Responsabilidad                                                                   |
|--------------------|-----------------------------------------------------------------------------------|
| Identity Server    | Autenticar usuarios y emitir JWT firmados con RSA.                                |
| API Gateway        | Centralizar la entrada HTTP, enrutar solicitudes y validar JWT.                   |
| Backend Gestión RH | Implementar los casos de uso de empleados, validar JWT y exigir el rol `RH_USER`. |
| MySQL              | Persistir los datos de empleados.                                                 |

### Comunicación entre servicios

- El cliente consume los endpoints publicados por el API Gateway.
- El Gateway reenvía las solicitudes de autenticación al Identity
  Server.
- Las solicitudes de empleados se enrutan al Backend Gestión RH.
- El Gateway y el backend consultan el endpoint JWKS para obtener la
  llave pública necesaria para verificar la firma de los JWT.
- El backend se conecta a MySQL mediante JDBC.
- La comunicación entre contenedores utiliza los nombres de servicio
  definidos en Docker Compose.


## Servicios y puertos

| Servicio             | Contenedor           | Puerto | Función                                        |
|----------------------|----------------------|-------:|------------------------------------------------|
| `mysql-rh`           | `mysql_gestion_rh`   |   3306 | Base de datos MySQL 8.0                        |
| `identity-server-rh` | `identity_server_rh` |   9000 | Autenticación y emisión de JWT                 |
| `backend-gestion-rh` | `api_gestion_rh`     |   9001 | API de empleados / Resource Server             |
| `api-gateway`        | `api_gateway`        |   9002 | Entrada HTTP, enrutamiento y validación de JWT |

El punto de entrada de la API es el Gateway. En un entorno productivo se
recomienda no publicar directamente los puertos del Identity Server, del
backend ni de la base de datos.

## Estructura del repositorio

``` text
practica-gestion-empleado/
├── api-gateway/              # Spring Cloud Gateway (WebFlux)
├── backend-gestion-rh/       # API de empleados (Resource Server)
├── identity-server-rh/       # Servicio de autenticación y emisión de JWT
├── collection-api-employee/  # Colección de peticiones HTTP
├── db-gestion-empleado/      # Scripts de base de datos
├── docker-db/                # Script init.sql
├── .env.example              # Plantilla de variables de entorno
├── .env                      # Variables locales; no versionar
├── .gitignore
├── .dockerignore
└── docker-compose.yml         # Orquestación de los servicios
```

Comprueba que la ruta del archivo `init.sql` configurada en
`docker-compose.yml` coincida con la ubicación real del script en el
repositorio.

## Tecnologías

| Categoría          | Tecnología                     |
|--------------------|--------------------------------|
| Lenguaje           | Java                           |
| Framework          | Spring Boot 2.7                |
| Seguridad          | Spring Security                |
| Tokens             | JWT, Nimbus JOSE + JWT y RSA   |
| Gateway            | Spring Cloud Gateway / WebFlux |
| Persistencia       | Spring Data JPA / Hibernate    |
| Pool de conexiones | HikariCP                       |
| Base de datos      | MySQL 8.0                      |
| Documentación API  | OpenAPI / Swagger (springdoc)  |
| Contenedores       | Docker                         |
| Orquestación       | Docker Compose                 |

## Requisitos previos

Antes de ejecutar el proyecto, asegúrate de contar con:

- Docker instalado.
- Git.
- Puertos disponibles: `3306`, `9000`, `9001` y `9002`.
- Opcionalmente, `curl`, Postman o Bruno para probar los endpoints.

## Configuración del entorno

### 1. Crear el archivo `.env`

El repositorio debe incluir `.env.example` como plantilla. Crea el
archivo local `.env`:

``` bash
cp .env.example .env
```

Edita `.env` y reemplaza los valores de ejemplo por credenciales
propias. El archivo `.env` contiene información sensible y no debe
subirse al repositorio.

### 2. Variables de entorno

La siguiente plantilla conserva las variables descritas por el proyecto.
Si la configuración del Gateway requiere CORS para un cliente web,
define el origen permitido de acuerdo con el entorno donde se ejecute
ese cliente.

``` dotenv
# ============ Base de datos MySQL ============
MYSQL_ROOT_PASSWORD=CAMBIAR_root_password
MYSQL_DATABASE=db_gestion_rh
MYSQL_USER=rh_admin
MYSQL_PASSWORD=CAMBIAR_db_password

# ============ Datasource del backend ============
SPRING_DATASOURCE_URL=jdbc:mysql://mysql-rh:3306/db_gestion_rh?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
SPRING_DATASOURCE_USERNAME=rh_admin
SPRING_DATASOURCE_PASSWORD=CAMBIAR_db_password

# ============ Identity Server ============
APP_SECURITY_PERMIT_ALL_PATHS_IDENTITY=/auth/login,/.well-known/jwks.json,/actuator/health,/swagger-ui/**,/swagger-ui.html,/v3/api-docs/**,/v3/api-docs
IDENTITY_SERVER_PORT=9000
APP_SECURITY_USER_USERNAME=jose
APP_SECURITY_USER_PASSWORD=CAMBIAR_user_password
APP_SECURITY_BCRYPT_STRENGTH=10
JWT_ISSUER=http://identity-server-rh:9000
JWT_AUDIENCES=gestion-rh
JWT_ACCESS_TOKEN_TTL=15m

# ============ Backend Gestión RH ============
GESTION_RH_SERVER_PORT=9001
JWT_JWK_SET_URI=http://identity-server-rh:9000/.well-known/jwks.json
APP_SECURITY_EMPLOYEES_PATH=/employees/**
APP_SECURITY_EMPLOYEES_ROLE=RH_USER
APP_SECURITY_PERMIT_ALL_PATHS=/actuator/health,/swagger-ui/**,/swagger-ui.html,/v3/api-docs/**,/v3/api-docs

# ============ API Gateway ============
GATEWAY_SERVER_PORT=9002
EMPLOYEE_SERVICE_URL=http://backend-gestion-rh:9001
IDENTITY_SERVER_URL=http://identity-server-rh:9000
GATEWAY_CSRF_ENABLED=false
GATEWAY_PUBLIC_PATHS=/auth/login,/auth/refresh,/actuator/health/**
```

### 3. Descripción de las variables principales

| Variable                                                    | Servicio          | Descripción                                                  |
|-------------------------------------------------------------|-------------------|--------------------------------------------------------------|
| `MYSQL_ROOT_PASSWORD`                                       | MySQL             | Contraseña del usuario administrador de MySQL.               |
| `MYSQL_DATABASE`                                            | MySQL             | Base de datos inicial.                                       |
| `MYSQL_USER` / `MYSQL_PASSWORD`                             | MySQL             | Credenciales del usuario de aplicación.                      |
| `SPRING_DATASOURCE_URL`                                     | Backend           | URL JDBC. El host debe ser el nombre del servicio de Docker. |
| `SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD` | Backend           | Credenciales de conexión a MySQL.                            |
| `APP_SECURITY_PERMIT_ALL_PATHS_IDENTITY`                    | Identity Server   | Rutas públicas del servicio de identidad.                    |
| `APP_SECURITY_USER_USERNAME` / `APP_SECURITY_USER_PASSWORD` | Identity Server   | Credenciales del usuario de prueba en memoria.               |
| `APP_SECURITY_BCRYPT_STRENGTH`                              | Identity Server   | Factor de trabajo de BCrypt.                                 |
| `JWT_ISSUER`                                                | Identity Server   | Emisor del token (`iss`).                                    |
| `JWT_AUDIENCES`                                             | Identity Server   | Audiencia del token (`aud`).                                 |
| `JWT_ACCESS_TOKEN_TTL`                                      | Identity Server   | Tiempo de vida del token de acceso.                          |
| `JWT_JWK_SET_URI`                                           | Gateway y backend | Endpoint JWKS para obtener la llave pública.                 |
| `APP_SECURITY_EMPLOYEES_PATH`                               | Backend           | Rutas protegidas de empleados.                               |
| `APP_SECURITY_EMPLOYEES_ROLE`                               | Backend           | Rol requerido para acceder a empleados.                      |
| `APP_SECURITY_PERMIT_ALL_PATHS`                             | Backend           | Rutas públicas del backend.                                  |
| `EMPLOYEE_SERVICE_URL`                                      | Gateway           | URL interna del backend de empleados.                        |
| `IDENTITY_SERVER_URL`                                       | Gateway           | URL interna del Identity Server.                             |
| `GATEWAY_CSRF_ENABLED`                                      | Gateway           | Habilita o deshabilita la protección CSRF.                   |
| `GATEWAY_PUBLIC_PATHS`                                      | Gateway           | Rutas que no requieren autenticación.                        |



## Ejecución con Docker Compose

### 1. Clonar el repositorio

``` bash
git clone <url-del-repositorio>
cd practica-gestion-empleado
```

### 2. Preparar la configuración

``` bash
cp .env.example .env
```

Edita `.env` antes de continuar.

### 3. Construir las imágenes e iniciar los servicios

``` bash
docker compose up -d --build
```

### 4. Comprobar el estado

``` bash
docker compose ps
```

### Detener los servicios

``` bash
# Detiene y elimina los contenedores; conserva el volumen de MySQL.
docker compose down

# Elimina los volúmenes y, por tanto, los datos persistidos.
docker compose down -v
```

## Pruebas de la API

Las solicitudes de la API se realizan a través del Gateway, publicado en
el puerto `9002`.

### 1. Autenticación

Solicita un token al Identity Server mediante el Gateway:

``` bash
curl -X POST http://localhost:9002/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"jose","password":"<APP_SECURITY_USER_PASSWORD>"}'
```

Sustituye la contraseña por el valor configurado en `.env`. Ajusta los
nombres de los campos si el DTO de autenticación utiliza una estructura
diferente.

Respuesta ilustrativa:

``` json
{
  "access_token": "eyJhbGciOiJSUzI1NiIs...",
  "token_type": "Bearer",
  "expires_in": 900
}
```

### 2. Consumir los endpoints protegidos

Asigna el token recibido a una variable:

``` bash
TOKEN="<access_token>"
```

Consultar la información del token:

``` bash
curl http://localhost:9002/employees/me \
  -H "Authorization: Bearer $TOKEN"
```

Listar empleados:

``` bash
curl http://localhost:9002/employees \
  -H "Authorization: Bearer $TOKEN"
```

### 3. Endpoints de empleados

| Método   | Ruta                      | Descripción                                     | Respuestas esperadas |
|----------|---------------------------|-------------------------------------------------|----------------------|
| `POST`   | `/employees`              | Crea empleados en lote. Recibe una lista JSON.  | `201`, `400`, `409`  |
| `GET`    | `/employees`              | Lista empleados.                                | `200`                |
| `GET`    | `/employees/{id}`         | Consulta un empleado por identificador.         | `200`, `404`         |
| `PUT`    | `/employees/{id}`         | Actualiza un empleado.                          | `200`, `400`, `404`  |
| `DELETE` | `/employees/{id}`         | Elimina un empleado.                            | `204`, `404`         |
| `GET`    | `/employees/search?name=` | Busca empleados por nombre.                     | `200`                |
| `GET`    | `/employees/me`           | Consulta claims seleccionados del token actual. | `200`                |


### 4. Respuestas de seguridad

| Código             | Significado                                                         |
|--------------------|---------------------------------------------------------------------|
| `401 Unauthorized` | No se envió un token válido, el token expiró o no pudo validarse.   |
| `403 Forbidden`    | El token es válido, pero el usuario no cuenta con el rol requerido. |

### 5. Documentación OpenAPI / Swagger

La documentación se puede consultar directamente en cada servicio, si
sus endpoints Swagger están habilitados y publicados:

- **Backend Gestión RH:** `http://localhost:9001/swagger-ui/index.html`
- **Identity Server:** `http://localhost:9000/swagger-ui/index.html`

El Gateway enruta las rutas de autenticación y empleados; no
necesariamente publica la interfaz Swagger de los servicios.

La carpeta `collection-api-employee/` contiene una colección de
peticiones que puedes importar en un cliente HTTP compatible.

## Flujo de autenticación y autorización

### Inicio de sesión

1.  El cliente envía las credenciales a `POST /auth/login` a través del
    Gateway.
2.  El Gateway reconoce la ruta pública y reenvía la solicitud al
    Identity Server.
3.  El Identity Server verifica la contraseña
4.  Si las credenciales son correctas, genera y firma un JWT con su
    llave privada RSA.
5.  El token se devuelve al cliente como `access_token`.

### Acceso a recursos protegidos

1.  El cliente envía una solicitud a `/employees/**` con el encabezado
    `Authorization: Bearer <token>`.
2.  El Gateway obtiene la llave pública desde el endpoint JWKS cuando la
    necesita y valida el token.
3.  Si el token es válido, reenvía la solicitud al backend.
4.  El backend también valida el JWT utilizando la llave pública
    publicada por el Identity Server.
5.  El backend convierte el claim `roles` en autoridades de Spring
    Security y exige `ROLE_RH_USER`.
6.  Si la autenticación y autorización son correctas, se procesa la
    operación solicitada.

### Claims relevantes del JWT

| Claim   | Propósito                                              |
|---------|--------------------------------------------------------|
| `iss`   | Identifica al emisor del token.                        |
| `aud`   | Identifica la audiencia destinataria.                  |
| `sub`   | Identifica al sujeto o usuario autenticado.            |
| `iat`   | Fecha de emisión.                                      |
| `exp`   | Fecha de expiración.                                   |
| `roles` | Roles asociados al usuario, por ejemplo `["RH_USER"]`. |

El backend antepone `ROLE_` al valor del claim `roles`. Por tanto, el
token debe contener `RH_USER` sin el prefijo, para que Spring Security
pueda evaluar `hasRole("RH_USER")`.

## Detalle de los servicios

### Identity Server (`identity-server-rh`)

Servicio responsable de autenticar usuarios y emitir tokens JWT. Está
construido con Spring Security y Nimbus JOSE + JWT.

### API Gateway (`api-gateway`)

| Identificador      | Predicado            | Destino                |
|--------------------|----------------------|------------------------|
| `employee-service` | `Path=/employees/**` | `EMPLOYEE_SERVICE_URL` |
| `identity-server`  | `Path=/auth/**`      | `IDENTITY_SERVER_URL`  |

**Seguridad:**

- Las rutas configuradas como públicas pueden consumirse sin token.
- El resto de las rutas requiere un JWT válido.
- Valida la firma del token utilizando el JWKS del Identity Server.
- CSRF se configura mediante `app.security.csrf-enabled`. En esta
  práctica aparece deshabilitado porque la autenticación utiliza Bearer
  tokens y no sesiones basadas en cookies.

### Backend Gestión RH (`backend-gestion-rh`)

API REST que implementa las operaciones de empleados y persiste la
información en MySQL.

**Seguridad:**

- Funciona como Resource Server.
- Valida la firma y expiración del JWT utilizando el endpoint JWKS.
- Convierte el claim `roles` en autoridades de Spring Security mediante
  un `JwtAuthenticationConverter` personalizado.
- Exige el rol `RH_USER` para las rutas `/employees/**`.

**Persistencia:**

Utiliza Spring Data JPA, Hibernate y HikariCP. La propiedad
`spring.jpa.hibernate.ddl-auto=validate` indica que Hibernate valida la
correspondencia entre las entidades y el esquema existente, pero no crea
ni modifica las tablas.

Configuración HikariCP descrita:

| Propiedad            |      Valor | Descripción                                        |
|----------------------|-----------:|----------------------------------------------------|
| `maximum-pool-size`  |         20 | Máximo de conexiones del pool.                     |
| `minimum-idle`       |          5 | Conexiones inactivas que se mantienen disponibles. |
| `connection-timeout` |    3000 ms | Tiempo máximo de espera para obtener una conexión. |
| `idle-timeout`       |  300000 ms | Tiempo antes de cerrar conexiones inactivas.       |
| `max-lifetime`       | 1200000 ms | Tiempo máximo de vida de una conexión.             |

### MySQL (`mysql-rh`)

Utiliza la imagen oficial `mysql:8.0`. La base de datos y el usuario de
aplicación se inicializan mediante las variables de entorno y los
scripts montados en `/docker-entrypoint-initdb.d/`.

## Base de datos

### Inicialización

La imagen oficial de MySQL ejecuta el proceso de inicialización cuando
el directorio de datos está vacío. En ese proceso:

1.  Configura la contraseña de root.
2.  Crea la base de datos indicada en `MYSQL_DATABASE`.
3.  Crea el usuario indicado en `MYSQL_USER` y le asigna
    `MYSQL_PASSWORD`.
4.  Ejecuta los archivos `.sql` y `.sh` encontrados en
    `/docker-entrypoint-initdb.d/`.

Ejemplo de configuración de volúmenes:

``` yaml
volumes:
  - ./docker-db/init.sql:/docker-entrypoint-initdb.d/init.sql:ro
  - mysql_rh_data:/var/lib/mysql
```

**Verifica la ruta del archivo:** el árbol del repositorio muestra
`docker-db/init.sql`, mientras que la configuración de montaje debe
apuntar exactamente a la ubicación real del archivo. Si tu
`docker-compose.yml` utiliza otra ruta, corrígela para que ambas
coincidan.

Si el volumen `mysql_rh_data` ya contiene datos, MySQL no vuelve a
ejecutar los scripts de inicialización. Para comenzar desde cero:

``` bash
docker compose down -v
docker compose up -d --build
```

Este procedimiento elimina los datos persistidos.

### Esquema de la base de datos

El proyecto utiliza `spring.jpa.hibernate.ddl-auto=validate`. En
consecuencia, las tablas, columnas, tipos, nulabilidad y restricciones
del script SQL deben ser compatibles con las entidades JPA del backend.
Si el esquema no coincide, el servicio puede fallar durante el arranque.

El contenido real de `init.sql` debe ser la fuente de verdad del
esquema. No sustituyas ese script por un ejemplo genérico sin verificar
antes las entidades y sus mapeos.

### Verificar la base de datos

``` bash
docker exec -it mysql_gestion_rh \
  mysql -u rh_admin -p db_gestion_rh \
  -e "SHOW TABLES;"
```

Para consultar la estructura de una tabla:

``` sql
DESCRIBE employees;
```

## Comandos útiles

``` bash
# Construir las imágenes e iniciar los servicios
docker compose up -d --build

# Consultar estado de los contenedores
docker compose ps

# Consultar logs de todos los servicios
docker compose logs -f

# Consultar logs de un servicio específico
docker compose logs -f api-gateway

# Reiniciar el Identity Server
docker compose restart identity-server-rh

# Reconstruir y recrear un servicio
docker compose up -d --build backend-gestion-rh

# Detener los servicios
docker compose down

# Detener y eliminar también los volúmenes
docker compose down -v

# Acceder a MySQL
docker exec -it mysql_gestion_rh mysql -u rh_admin -p
```
------------------------------------------------------------------------

## Capturas de funcionamiento

### Contenedores Docker

![Contenedores Docker](docs/images/ejecucion-contenedores.png)

### Documentación Swagger

![Swagger API](docs/images/openapi-docs-empleado.png)

### Autenticación JWT

![Autenticación JWT](docs/images/auth-token.png)

### Consulta de empleados

![Listado de empleados](docs/images/listado-empleados.png)

### Creación de empleados

![Validacion de empleados](docs/images/validacion-empleado-existe.png)
