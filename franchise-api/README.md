# Franchise API

API REST desarrollada con **Spring Boot** para administrar franquicias,
sucursales y productos.

El proyecto permite:

-   Crear franquicias.
-   Crear sucursales asociadas a una franquicia.
-   Crear productos asociados a una sucursal.
-   Actualizar el nombre de una franquicia.
-   Actualizar el nombre de una sucursal.
-   Actualizar el nombre de un producto.
-   Eliminar productos.
-   Actualizar el stock de un producto.
-   Consultar el producto con mayor stock de cada sucursal de una
    franquicia.
-   Persistir la información en PostgreSQL mediante Spring Data R2DBC.
-   Ejecutar PostgreSQL mediante Docker Compose.
-   Utilizar programación reactiva con Mono y Flux.
-   Validar reglas de negocio mediante casos de uso y tests unitarios.

------------------------------------------------------------------------

## 1. Tecnologías

-   Java 21
-   Spring Boot
-   Spring WebFlux
-   Project Reactor
-   Spring Data R2DBC
-   PostgreSQL
-   Gradle
-   Docker / Docker Compose
-   JUnit 5
-   Mockito

------------------------------------------------------------------------

## 2. Requisitos previos

Para ejecutar el proyecto localmente se necesita:

-   Java 21
-   Docker y Docker Compose
-   Git

Se puede comprobar la instalación de Java con:

``` bash
java -version
```

Y Docker con:

``` bash
docker --version
docker compose version
```

------------------------------------------------------------------------

## 3. Arquitectura

El proyecto utiliza una separación por responsabilidades, organizada en
capas de dominio, aplicación e infraestructura.

``` text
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
                    ├── repository
                    └── adapter
```

### Domain

Contiene los conceptos principales del negocio:

-   `Franchise`
-   `Branch`
-   `Product`
-   Interfaces de repositorio.

### Application

Contiene los casos de uso de la aplicación, por ejemplo:

-   Crear franquicia.
-   Crear sucursal.
-   Crear producto.
-   Eliminar producto.
-   Actualizar stock.
-   Consultar productos con mayor stock.

Los casos de uso encapsulan las reglas de negocio y coordinan el acceso
a los repositorios.

### Infrastructure

Contiene los detalles técnicos:

-   Controladores REST.
-   Entidades de persistencia.
-   Repositorios Spring Data R2DBC.
-   Adaptadores de persistencia.

La persistencia utiliza el patrón **Repository / Adapter**, permitiendo
desacoplar el dominio de la tecnología de persistencia.

------------------------------------------------------------------------

## 4. Programación reactiva

La aplicación utiliza **Spring WebFlux** y **Project Reactor** para
implementar los flujos de procesamiento de manera reactiva.

Se utilizan:

-   `Mono` para operaciones que retornan cero o un elemento.
-   `Flux` para operaciones que retornan múltiples elementos.

Los casos de uso utilizan operadores de Reactor como `flatMap`,
`flatMapMany`, `filter`, `reduce`, `switchIfEmpty` y `then`.

Esto permite construir los flujos de negocio de forma reactiva y evitar
bloqueos durante el procesamiento de las operaciones.

------------------------------------------------------------------------

## 5. Persistencia

La aplicación utiliza **PostgreSQL** como base de datos y **Spring Data
R2DBC** para realizar el acceso reactivo a los datos.

PostgreSQL se ejecuta mediante Docker Compose.

Configuración local utilizada por la aplicación:

``` yaml
spring:
  r2dbc:
    url: r2dbc:postgresql://localhost:5432/franchise
    username: postgres
    password: postgres
```

La persistencia utiliza adaptadores de repositorio que implementan las
interfaces definidas en el dominio.

El flujo general es:

``` text
Use Case
    |
    v
Repository Interface
    |
    v
Repository Adapter
    |
    v
R2DBC Repository
    |
    v
PostgreSQL
```

------------------------------------------------------------------------

## 6. Ejecutar PostgreSQL con Docker Compose

Desde la raíz del proyecto:

``` bash
docker compose up -d
```

Para verificar que el contenedor está ejecutándose:

``` bash
docker ps
```

Para detener los servicios:

``` bash
docker compose down
```

El proyecto utiliza un volumen de Docker para conservar la información
de PostgreSQL:

``` yaml
volumes:
  postgres_data:
```

------------------------------------------------------------------------

## 7. Ejecutar la aplicación

Con PostgreSQL ejecutándose, iniciar la aplicación con Gradle:

### Windows

``` bash
gradlew.bat bootRun
```

### Linux / macOS

``` bash
./gradlew bootRun
```

La aplicación estará disponible en:

``` text
http://localhost:8080
```

------------------------------------------------------------------------

## 8. Ejecutar los tests

Para ejecutar todos los tests:

### Windows

``` bash
gradlew.bat clean test
```

### Linux / macOS

``` bash
./gradlew clean test
```

También se puede ejecutar el build completo:

``` bash
gradlew.bat clean build
```

El proyecto contiene tests unitarios para los casos de uso y las
principales reglas de negocio.

------------------------------------------------------------------------

## 9. Endpoints principales

La API utiliza como recurso principal:

``` text
/api/franchises
```

### Crear una franquicia

``` http
POST /api/franchises
```

Ejemplo:

``` json
{
  "name": "Franquicia Test"
}
```

------------------------------------------------------------------------

### Actualizar nombre de una franquicia

``` http
PATCH /api/franchises/{franchiseId}
```

Ejemplo:

``` http
PATCH /api/franchises/1
```

Body:

``` json
{
  "name": "Franquicia Actualizada"
}
```

------------------------------------------------------------------------

### Crear una sucursal

``` http
POST /api/franchises/{franchiseId}/branches
```

Ejemplo:

``` json
{
  "name": "Sucursal Centro"
}
```

------------------------------------------------------------------------

### Actualizar nombre de una sucursal

``` http
PATCH /api/franchises/{franchiseId}/branches/{branchId}
```

Ejemplo:

``` http
PATCH /api/franchises/1/branches/2
```

Body:

``` json
{
  "name": "Sucursal Centro Actualizada"
}
```

------------------------------------------------------------------------

### Crear un producto

``` http
POST /api/franchises/{franchiseId}/branches/{branchId}/products
```

Ejemplo:

``` json
{
  "name": "Producto A",
  "stock": 10
}
```

Respuesta esperada:

``` json
{
  "id": 1,
  "name": "Producto A",
  "stock": 10
}
```

------------------------------------------------------------------------

### Actualizar nombre de un producto

``` http
PATCH /api/franchises/{franchiseId}/branches/{branchId}/products/{productId}
```

Ejemplo:

``` http
PATCH /api/franchises/1/branches/2/products/3
```

Body:

``` json
{
  "name": "Producto Actualizado"
}
```

------------------------------------------------------------------------

### Eliminar un producto

``` http
DELETE /api/franchises/{franchiseId}/branches/{branchId}/products/{productId}
```

Ejemplo:

``` http
DELETE /api/franchises/1/branches/1/products/1
```

------------------------------------------------------------------------

### Actualizar stock

``` http
PATCH /api/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock
```

Ejemplo:

``` json
{
  "stock": 25
}
```

Respuesta:

``` json
{
  "id": 1,
  "name": "Producto A",
  "stock": 25
}
```

El stock no puede ser `null` ni negativo.

------------------------------------------------------------------------

### Consultar producto con mayor stock por sucursal

``` http
GET /api/franchises/{franchiseId}/products/max-stock
```

Ejemplo:

``` http
GET /api/franchises/1/products/max-stock
```

Respuesta:

``` json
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

El endpoint devuelve el producto con mayor stock de cada sucursal
perteneciente a la franquicia consultada.

------------------------------------------------------------------------

## 10. Validaciones y manejo de errores

Las reglas de negocio se validan dentro de los casos de uso.

Entre las validaciones implementadas se encuentran:

-   La franquicia debe existir.
-   La sucursal debe pertenecer a la franquicia indicada.
-   El producto debe pertenecer a la sucursal indicada.
-   El stock no puede ser `null`.
-   El stock no puede ser negativo.
-   No se permite operar sobre recursos inexistentes.

Cuando un recurso no existe se utiliza `ResourceNotFoundException`.

Las reglas de negocio inválidas generan las excepciones
correspondientes, evitando que una operación inválida llegue a la capa
de persistencia.

------------------------------------------------------------------------

## 11. Modelo de dominio

La estructura conceptual del dominio es:

``` text
Franchise
    |
    +── Branch
    |      |
    |      +── Product
    |
    +── Branch
           |
           +── Product
```

Una franquicia contiene una lista de sucursales.

Una sucursal contiene una lista de productos.

Un producto contiene:

-   `id`
-   `name`
-   `stock`

------------------------------------------------------------------------

## 12. Reglas principales del negocio

El proyecto aplica las siguientes reglas:

1.  Una sucursal pertenece a una franquicia.
2.  Un producto pertenece a una sucursal.
3.  El stock debe ser un valor válido, mayor o igual a cero.
4.  Para actualizar el stock se valida la existencia de la franquicia,
    sucursal y producto.
5.  Para eliminar un producto se valida que la franquicia y sucursal
    existan y que el producto pertenezca a la sucursal.
6.  El cálculo de mayor stock se realiza individualmente para cada
    sucursal.

------------------------------------------------------------------------

## 13. Flujo de una operación

Ejemplo: actualización del stock.

``` text
HTTP Request
     |
     v
ProductController
     |
     v
UpdateProductStockUseCase
     |
     +--> Validar stock
     |
     +--> Buscar franquicia
     |
     +--> Buscar sucursal
     |
     +--> Validar producto
     |
     v
ProductRepository
     |
     v
PostgreSQL
```

Esta separación permite mantener las reglas de negocio independientes de
los detalles de infraestructura.

------------------------------------------------------------------------

## 14. Estructura del proyecto

``` text
franchise-api
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com.franchise.franchise_api
│   │   │       ├── application
│   │   │       │   └── usecase
│   │   │       ├── domain
│   │   │       │   ├── model
│   │   │       │   └── repository
│   │   │       └── infrastructure
│   │   │           ├── controller
│   │   │           └── persistence
│   │   │               ├── entity
│   │   │               └── repository
│   │   └── resources
│   │       └── application.yaml
│   │
│   └── test
│
├── build.gradle
├── docker-compose.yml
├── gradlew
├── gradlew.bat
├── settings.gradle
├── .gitignore
└── README.md
```

------------------------------------------------------------------------

## 15. Consideraciones

-   PostgreSQL se ejecuta mediante Docker Compose.
-   La información de PostgreSQL puede persistir mediante el volumen
    configurado en `docker-compose.yml`.
-   La persistencia utiliza Spring Data R2DBC.
-   Los adaptadores conectan las interfaces de dominio con R2DBC.
-   Los casos de uso encapsulan las reglas de negocio.
-   El dominio utiliza interfaces de repositorio para desacoplar la
    persistencia.
-   La aplicación utiliza Spring WebFlux y Project Reactor.
-   La persistencia utiliza Spring Data R2DBC.
-   La validación del stock evita valores negativos y nulos.
-   El cálculo de mayor stock se realiza individualmente para cada
    sucursal.
-   La aplicación Spring Boot se ejecuta localmente y se conecta al
    PostgreSQL expuesto por Docker Compose.

------------------------------------------------------------------------

## 16. Autor

Proyecto desarrollado como solución al reto técnico de API para gestión
de franquicias, sucursales y productos.
