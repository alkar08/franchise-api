# Franchise API

API REST desarrollada con Spring Boot para gestionar franquicias, sucursales y productos.

## 1. Descripción

Una franquicia está compuesta por:

- Un nombre.
- Un listado de sucursales.

Una sucursal está compuesta por:

- Un nombre.
- Un listado de productos.

Un producto está compuesto por:

- Un nombre.
- Una cantidad de stock.

La solución implementa las operaciones principales solicitadas en el reto y utiliza PostgreSQL como sistema de persistencia.

---

## 2. Requisitos del reto implementados

| Requisito | Implementación |
|---|---|
| Spring Boot | Sí |
| Crear franquicia | Sí |
| Crear sucursal | Sí |
| Crear producto | Sí |
| Eliminar producto | Sí |
| Modificar stock | Sí |
| Consultar producto con mayor stock por sucursal | Sí |
| Persistencia de datos | PostgreSQL |
| Docker | PostgreSQL mediante Docker Compose |
| Tests unitarios | Sí |
| Validaciones | Sí |

### Puntos extra

| Punto extra | Estado |
|---|---|
| Empaquetar la aplicación con Docker | Pendiente |
| Programación funcional/reactiva | No implementada |
| Actualizar nombre de franquicia | Pendiente |
| Actualizar nombre de sucursal | Pendiente |
| Actualizar nombre de producto | Pendiente |
| Infraestructura como código | No implementada |
| Despliegue completo en la nube | No implementado |

---

## 3. Tecnologías utilizadas

- Java
- Spring Boot
- Spring Data JPA
- Hibernate
- PostgreSQL
- Gradle
- Docker
- Docker Compose
- JUnit 5
- Mockito

---

## 4. Arquitectura

El proyecto utiliza una separación por responsabilidades, manteniendo el dominio desacoplado de la infraestructura de persistencia.

```text
                    ┌──────────────────────────┐
                    │      Infrastructure      │
                    │                          │
                    │ Controllers              │
                    │ JPA Repositories         │
                    │ Persistence Entities     │
                    └────────────┬─────────────┘
                                 │
                                 ▼
                    ┌──────────────────────────┐
                    │       Application        │
                    │                          │
                    │ Use Cases                │
                    │ Requests / DTOs           │
                    └────────────┬─────────────┘
                                 │
                                 ▼
                    ┌──────────────────────────┐
                    │          Domain          │
                    │                          │
                    │ Franchise                │
                    │ Branch                   │
                    │ Product                  │
                    │ Repository interfaces    │
                    └──────────────────────────┘
```

La persistencia utiliza el patrón **Repository / Adapter**.

Las interfaces de repositorio pertenecen al dominio, mientras que sus implementaciones se encuentran en infraestructura.

Por ejemplo:

```text
FranchiseRepository
        ▲
        │
FranchiseRepositoryAdapter
        │
        ▼
FranchiseJpaRepository
        │
        ▼
PostgreSQL
```

Los casos de uso encapsulan las reglas de negocio y utilizan las interfaces del dominio para acceder a la persistencia.

---

## 5. Estructura del proyecto

```text
src
└── main
    └── java
        └── com.franchise.franchise_api
            ├── domain
            │   ├── model
            │   └── repository
            │
            ├── application
            │   └── usecase
            │
            └── infrastructure
                ├── controller
                └── persistence
                    ├── entity
                    └── repository
```

### Domain

Contiene los modelos de negocio y las interfaces de repositorio.

### Application

Contiene los casos de uso que representan las operaciones del sistema.

### Infrastructure

Contiene los controladores REST y la implementación de persistencia con Spring Data JPA.

---

## 6. Persistencia

La aplicación utiliza PostgreSQL.

PostgreSQL se ejecuta mediante Docker Compose.

El archivo `docker-compose.yml` configura:

- PostgreSQL 16 Alpine.
- Base de datos: `franchise`.
- Usuario: `postgres`.
- Password: `postgres`.
- Puerto: `5432`.
- Volumen persistente: `postgres_data`.

La aplicación Spring Boot se ejecuta localmente y se conecta a PostgreSQL mediante JDBC.

---

## 7. Configuración de PostgreSQL

La configuración utilizada por la aplicación es:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/franchise
    username: postgres
    password: postgres
```

Hibernate está configurado para actualizar automáticamente el esquema:

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: update
```

Durante el desarrollo también se encuentra habilitado el logging de SQL.

---

## 8. Ejecución del proyecto

### 8.1 Requisitos previos

Tener instalado:

- Java
- Docker
- Docker Compose

### 8.2 Levantar PostgreSQL

Desde la raíz del proyecto:

```bash
docker compose up -d
```

Verificar el contenedor:

```bash
docker ps
```

Para detener PostgreSQL:

```bash
docker compose down
```

El volumen configurado permite conservar los datos de PostgreSQL entre ejecuciones del contenedor.

### 8.3 Ejecutar la aplicación

La aplicación Spring Boot se ejecuta localmente mediante Gradle.

En Windows:

```bash
gradlew.bat bootRun
```

En Linux/macOS:

```bash
./gradlew bootRun
```

La API estará disponible en:

```text
http://localhost:8080
```

> Nota: actualmente Docker Compose levanta PostgreSQL. La aplicación Spring Boot no se ejecuta mediante Docker porque el proyecto no incluye un `Dockerfile`.

---

## 9. Construcción del proyecto

Para limpiar, compilar y ejecutar los tests:

### Windows

```bash
gradlew.bat clean build
```

### Linux/macOS

```bash
./gradlew clean build
```

El artefacto generado estará disponible en:

```text
build/libs/
```

---

## 10. Endpoints

### Crear una franquicia

```http
POST /api/franchises
```

Ejemplo:

```json
{
  "name": "Franquicia Test"
}
```

---

### Crear una sucursal

```http
POST /api/franchises/{franchiseId}/branches
```

Ejemplo:

```json
{
  "name": "Sucursal Centro"
}
```

---

### Crear un producto

```http
POST /api/franchises/{franchiseId}/branches/{branchId}/products
```

Ejemplo:

```json
{
  "name": "Producto A",
  "stock": 10
}
```

---

### Eliminar un producto

```http
DELETE /api/franchises/{franchiseId}/branches/{branchId}/products/{productId}
```

---

### Actualizar el stock de un producto

```http
PATCH /api/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock
```

Ejemplo:

```json
{
  "stock": 25
}
```

El stock no puede ser `null` ni negativo.

---

### Consultar el producto con mayor stock por sucursal

```http
GET /api/franchises/{franchiseId}/products/max-stock
```

Ejemplo de respuesta:

```json
[
  {
    "branchId": 1,
    "branchName": "Sucursal Centro",
    "productId": 3,
    "productName": "Producto B",
    "stock": 50
  }
]
```

La respuesta contiene como máximo un producto con mayor stock por cada sucursal que tenga productos.

---

## 11. Validaciones y reglas de negocio

Las reglas de negocio se mantienen dentro de los casos de uso.

Entre las validaciones implementadas se encuentran:

- La franquicia debe existir antes de crear una sucursal.
- La sucursal debe pertenecer a la franquicia indicada.
- El producto debe pertenecer a la sucursal indicada.
- El stock no puede ser `null`.
- El stock no puede ser negativo.
- No se permite actualizar el stock de un producto que no pertenezca a la sucursal indicada.
- No se permite operar sobre una franquicia inexistente.
- No se permite operar sobre una sucursal inexistente.

Cuando un recurso no existe se utiliza `ResourceNotFoundException`.

---

## 12. Tests

El proyecto incluye tests unitarios para los principales casos de uso.

Entre ellos:

- Crear franquicia.
- Crear sucursal.
- Crear producto.
- Eliminar producto.
- Actualizar stock.
- Obtener productos con mayor stock.

Los tests se ejecutan mediante Gradle:

```bash
gradlew.bat test
```

En Linux/macOS:

```bash
./gradlew test
```

---

## 13. Ejemplo de flujo completo

### 1. Levantar PostgreSQL

```bash
docker compose up -d
```

### 2. Ejecutar la aplicación

```bash
gradlew.bat bootRun
```

### 3. Crear una franquicia

```http
POST http://localhost:8080/api/franchises
```

```json
{
  "name": "Franquicia Test"
}
```

### 4. Crear una sucursal

```http
POST http://localhost:8080/api/franchises/1/branches
```

```json
{
  "name": "Sucursal Centro"
}
```

### 5. Crear un producto

```http
POST http://localhost:8080/api/franchises/1/branches/1/products
```

```json
{
  "name": "Producto A",
  "stock": 10
}
```

### 6. Actualizar stock

```http
PATCH http://localhost:8080/api/franchises/1/branches/1/products/1/stock
```

```json
{
  "stock": 25
}
```

### 7. Consultar mayor stock

```http
GET http://localhost:8080/api/franchises/1/products/max-stock
```

---

## 14. Modelo conceptual

```text
Franchise
│
├── id
├── name
│
└── branches
    │
    ├── id
    ├── name
    │
    └── products
        │
        ├── id
        ├── name
        └── stock
```

Relaciones JPA:

```text
Franchise 1 ──────── N Branch
Branch    1 ──────── N Product
```

Las entidades de persistencia representan estas relaciones mediante:

- `@OneToMany`
- `@ManyToOne`

---

## 15. Consideraciones

- PostgreSQL se ejecuta mediante Docker Compose.
- La aplicación Spring Boot se ejecuta localmente mediante Gradle.
- La información de PostgreSQL puede persistir mediante el volumen configurado en `docker-compose.yml`.
- No existe actualmente un `Dockerfile` para la aplicación.
- Las relaciones entre franquicia, sucursal y producto están representadas mediante entidades JPA.
- Los casos de uso encapsulan las reglas de negocio.
- El dominio utiliza interfaces de repositorio para desacoplar la persistencia.
- La validación del stock evita valores negativos y nulos.
- El cálculo de mayor stock se realiza individualmente para cada sucursal.
- La solución utiliza PostgreSQL como sistema de persistencia.

---

## 16. Autor

**Juan Andrés SS**
