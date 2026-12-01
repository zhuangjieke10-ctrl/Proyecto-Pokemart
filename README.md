# Pokémart

**API REST para la gestión del catálogo de una tienda de Pokémon, desarrollada con Java 17 y Spring Boot 4.**

Pokémart permite **listar, crear, modificar y eliminar** Pokémon a través de una API REST que trabaja con JSON. El proyecto se ha construido de forma incremental, práctica a práctica, aplicando **Clean Architecture** y organizando el código por funcionalidades mediante **Vertical Slicing**.

<img src="documentation/pokemon/images/pokemart.png" alt="Pokémart">

---

## Índice

1. [Tecnologías](#tecnologías)
2. [Funcionalidades](#funcionalidades)
3. [Puesta en marcha](#puesta-en-marcha)
4. [Endpoints de la API](#endpoints-de-la-api)
5. [Arquitectura](#arquitectura)
6. [Estructura del proyecto](#estructura-del-proyecto)
7. [Flujo de una petición](#flujo-de-una-petición)
8. [Documentación detallada](#documentación-detallada)
9. [Equipo y forma de trabajo](#equipo-y-forma-de-trabajo)

---

## Tecnologías

| Tecnología | Uso en el proyecto |
|---|---|
| **Java 17** | Lenguaje del proyecto (`record`, *pattern matching*, *text blocks*). |
| **Spring Boot 4** | Arranque de la aplicación, inyección de dependencias y configuración automática. |
| **Spring Web MVC** | Controlador REST (`@RestController`) y gestión de peticiones HTTP. |
| **Jackson** | Conversión automática Java ⇄ JSON de los DTO. |
| **Bean Validation** (`spring-boot-starter-validation`) | Validación de los datos de entrada con anotaciones (`@NotBlank`, `@Min`, `@Max` y una anotación propia). |
| **MapStruct** | Generación automática de los *mappers* entre DTO, comandos y modelo. |
| **Lombok** | Eliminación de código repetitivo (*getters*, constructores, *builder*). |
| **Maven** | Gestión de dependencias y construcción (incluye *Maven Wrapper*). |
| **Git + Git Flow** | Control de versiones y trabajo en equipo por ramas. |

## Funcionalidades

| Operación | Método y ruta | Respuesta correcta | Errores posibles |
|---|---|---|---|
| Listar Pokémon | `GET /api/v1/pokemons` | `200 OK` + lista en JSON | — |
| Crear Pokémon | `POST /api/v1/pokemons` | `201 Created` + cabecera `Location` + Pokémon creado | `400` |
| Modificar Pokémon | `PUT /api/v1/pokemons/{id}` | `200 OK` + Pokémon modificado | `400`, `404` |
| Eliminar Pokémon | `DELETE /api/v1/pokemons/{id}` | `204 No Content` | `404` |

Además, la aplicación incluye:

- **Validación** de los datos recibidos (nombre sin espacios, tipo obligatorio, precio entre 0 y 100).
- **Gestión centralizada de errores** con respuestas en formato estándar `ProblemDetail` (RFC 9457) y el código HTTP adecuado (`400`, `404`, `500`…).
- **Formularios HTML** de prueba para crear y eliminar, que consumen la API con `fetch`.
- **Repositorio en memoria** con tres Pokémon de ejemplo (Bulbasaur, Charmander y Squirtle).

> **Almacenamiento:** `PokemonRepositoryMockImpl` guarda los datos en un `Map` en memoria. Los cambios se mantienen mientras la aplicación está en marcha, pero se pierden al reiniciarla.

## Puesta en marcha

### Requisitos

- JDK 17 o superior.
- No hace falta instalar Maven: el proyecto incluye *Maven Wrapper* (`mvnw`).

### Ejecutar

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

También se puede ejecutar directamente la clase `StoreApplication.java` desde el IDE. La aplicación arranca en <http://localhost:8080>.

### Probar rápidamente

```bash
# Listar
curl -i http://localhost:8080/api/v1/pokemons

# Crear
curl -i -X POST http://localhost:8080/api/v1/pokemons \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Pikachu","tipo":"Electrico","foto":"https://ejemplo.com/pikachu.png","precio":35.5}'
```

También se pueden usar los formularios de prueba:

- Crear: <http://localhost:8080/formulario-crear-pokemon.html>
- Eliminar: <http://localhost:8080/formulario-eliminar-pokemon.html>

> 📷 **[IMAGEN PENDIENTE — `documentation/pokemon/images/rest-listar.png`]**
> Captura de Postman, Thunder Client o el navegador mostrando la respuesta JSON de `GET http://localhost:8080/api/v1/pokemons` con los tres Pokémon de ejemplo.

## Endpoints de la API

URL base: `http://localhost:8080/api/v1/pokemons`

### Cuerpo de las peticiones (`PokemonRequest`)

```json
{
  "nombre": "Pikachu",
  "tipo": "Electrico",
  "foto": "https://ejemplo.com/pikachu.png",
  "precio": 35.5
}
```

| Campo | Tipo | Reglas |
|---|---|---|
| `nombre` | texto | Obligatorio. Sin espacios ni saltos de línea. |
| `tipo` | texto | Obligatorio. |
| `foto` | texto (URL) | Opcional. |
| `precio` | número | Entre `0` y `100`. |

### Respuesta (`PokemonResponse`)

```json
{
  "id": 4,
  "nombre": "Pikachu",
  "tipo": "Electrico",
  "foto": "https://ejemplo.com/pikachu.png",
  "precio": 35.5,
  "createdAt": "2026-12-01T18:30:12.345678"
}
```

La referencia completa de cada endpoint, con ejemplos y códigos de estado, está en [API REST](documentation/api-rest.md).

## Arquitectura

El proyecto combina dos ideas:

- **Vertical Slicing:** el código se agrupa por **funcionalidad** (*slice*). Hoy existen dos: `pokemon`, con todo lo relativo a los Pokémon, y `common`, con lo que comparten todos los *slices* (la gestión de errores). Añadir un nuevo recurso, como `entrenador`, consiste en crear un *slice* nuevo sin tocar los existentes.
- **Clean Architecture:** dentro de cada *slice*, el código se divide en capas con una regla clara: **las dependencias apuntan siempre hacia el dominio**.

```mermaid
flowchart LR
    subgraph pokemon["Slice pokemon"]
        direction LR
        I["Infrastructure<br/>Controller, DTO, Mapper,<br/>Repositorio mock, Config"] --> A["Application<br/>Services, UseCases,<br/>Commands"]
        A --> D["Domain<br/>Pokemon, PokemonRepository,<br/>Excepciones"]
        I -. implementa .-> D
    end
    subgraph common["Slice common"]
        E["GlobalExceptionHandler<br/>ApiError"]
    end
    pokemon -. sus errores los gestiona .-> common
```

| Capa | Responsabilidad | Ejemplos |
|---|---|---|
| **Domain** | Modelo y reglas del negocio. No conoce Spring, HTTP ni la forma de guardar los datos. | `Pokemon`, `PokemonRepository`, `PokemonNotFoundException` |
| **Application** | Casos de uso: qué puede hacer el usuario con el sistema. | `CreatePokemonUseCase`, `CreatePokemonService`, `CreatePokemonCommand` |
| **Infrastructure** | Comunicación con el exterior: web, persistencia, configuración. | `PokemonController`, `PokemonMapper`, `PokemonRepositoryMockImpl`, `PokemonConfig` |

La explicación completa (principios, patrones utilizados y motivos de cada decisión) está en [Arquitectura](documentation/arquitectura.md).

## Estructura del proyecto

```text
src/main/java/es/etg/daw/dawes/store
├── StoreApplication.java                 # Punto de entrada de Spring Boot
├── common/                               # SLICE COMÚN
│   └── infraestructure/web/error/
│       ├── ApiError.java                 # Catálogo de errores (estado HTTP + claves de mensaje)
│       ├── CustomResponse.java           # Respuesta de error de la versión MVC (ya no se usa)
│       └── GlobalExceptionHandler.java   # Gestión global de excepciones
└── pokemon/                              # SLICE POKÉMON
    ├── domain/
    │   ├── model/Pokemon.java
    │   ├── repository/CRUDRepository.java
    │   ├── repository/PokemonRepository.java
    │   └── error/EntityNotFoundException/
    │       ├── EntityNotFoundException.java
    │       └── PokemonNotFoundException.java
    ├── application/
    │   ├── command/                      # CreatePokemonCommand, EditPokemonCommand
    │   ├── usecase/                      # Create, Find, Edit, Delete
    │   └── service/                      # Create, List, Edit, Delete
    └── infraestructure/
        ├── config/PokemonConfig.java     # Registro de los UseCases como beans
        ├── db/repository/mock/           # PokemonRepositoryMockImpl + PokemonFactory
        ├── mapper/PokemonMapper.java     # MapStruct
        └── web/
            ├── mvc/controller/PokemonController.java
            ├── mvc/dto/                  # PokemonRequest, PokemonResponse
            └── validation/               # @NombradoPokemon + validador

src/main/resources
├── application.properties
├── messages.properties                   # Textos de errores y validaciones
└── static/                               # Formularios HTML de prueba (crear y eliminar)
```

## Flujo de una petición

Ejemplo con la creación de un Pokémon (`POST /api/v1/pokemons`):

```mermaid
sequenceDiagram
    actor C as Cliente
    participant J as Jackson + Bean Validation
    participant PC as PokemonController
    participant M as PokemonMapper
    participant S as CreatePokemonService
    participant U as CreatePokemonUseCase
    participant R as PokemonRepository (mock)

    C->>J: POST /api/v1/pokemons (JSON)
    J->>PC: PokemonRequest validado (@Valid)
    PC->>M: toCommand(request)
    M-->>PC: CreatePokemonCommand
    PC->>S: createPokemon(command)
    S->>U: create(command)
    U->>R: save(pokemon)
    R-->>U: Pokemon con id
    U-->>PC: Pokemon
    PC->>M: toResponse(pokemon)
    PC-->>C: 201 Created + Location + JSON
```

Si los datos no son válidos, la petición no llega al servicio: se devuelve `400 Bad Request` con el detalle de los errores (ver [Validaciones](documentation/validaciones.md) y [Gestión de errores](documentation/gestion-errores.md)).

## Documentación detallada

**Fundamentos del proyecto**

- [Arquitectura: Clean Architecture y Vertical Slicing](documentation/arquitectura.md)
- [Flujo de trabajo con Git (Git Flow)](documentation/git-flow.md)

**Operaciones del CRUD** (cada guía recoge la versión MVC inicial y la versión REST actual)

- [Listar Pokémon — GET](documentation/pokemon/listar.md)
- [Crear Pokémon — POST](documentation/pokemon/crear.md)
- [Modificar Pokémon — PUT](documentation/pokemon/editar.md)
- [Eliminar Pokémon — DELETE](documentation/pokemon/eliminar.md)

**Prácticas técnicas**

- [Repositorios](documentation/repositorios.md)
- [MapStruct](documentation/mapstruct.md)
- [Validaciones](documentation/validaciones.md)
- [Gestión de errores](documentation/gestion-errores.md)
- [API REST: migración, Jackson y referencia de endpoints](documentation/api-rest.md)
- [Cliente REST en Java](documentation/cliente-rest.md)

## Equipo y forma de trabajo

| Integrante | GitHub |
|---|---|
| Jieke [COMPLETAR apellidos] | [@zhuangjieke10-ctrl](https://github.com/zhuangjieke10-ctrl) |
| Cristian David | [COMPLETAR usuario] |
| Mauro Díaz Rodríguez | [COMPLETAR usuario] |

El proyecto se ha desarrollado con **Git Flow**: cada práctica se implementa en una rama `feature/*`, se integra en `develop` y las versiones estables pasan a `main`. Más detalles en [Git Flow](documentation/git-flow.md).
