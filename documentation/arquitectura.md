# Arquitectura del proyecto

[← Volver al README](../README.md)

Este documento explica **qué arquitectura usa Pokémart, por qué la hemos elegido y cómo se refleja en el código**.

## Índice

1. [Visión general](#1-visión-general)
2. [Clean Architecture](#2-clean-architecture)
3. [Vertical Slicing](#3-vertical-slicing)
4. [Las capas en detalle](#4-las-capas-en-detalle)
5. [Patrones y técnicas utilizadas](#5-patrones-y-técnicas-utilizadas)
6. [Recorrido completo de una petición](#6-recorrido-completo-de-una-petición)
7. [Ventajas que nos ha aportado](#7-ventajas-que-nos-ha-aportado)

---

## 1. Visión general

Pokémart combina dos enfoques complementarios:

| Enfoque | Pregunta que responde | Cómo se ve en el proyecto |
|---|---|---|
| **Vertical Slicing** | ¿Cómo agrupamos el código? | Por funcionalidad: paquetes `pokemon` y `common`. |
| **Clean Architecture** | ¿Cómo organizamos el código dentro de cada funcionalidad? | Por capas: `domain`, `application` e `infraestructure`. |

```mermaid
flowchart TB
    subgraph store["es.etg.daw.dawes.store"]
        direction LR
        subgraph pokemon["pokemon"]
            direction TB
            pi[infraestructure] --> pa[application] --> pd[domain]
        end
        subgraph futuro["entrenador (futuro)"]
            direction TB
            ei[infraestructure] --> ea[application] --> ed[domain]
        end
        subgraph common["common"]
            ci[infraestructure<br/>gestión de errores]
        end
    end
```

## 2. Clean Architecture

Clean Architecture es un estilo de arquitectura propuesto por Robert C. Martin cuyo objetivo es que **la lógica de negocio no dependa de los detalles técnicos** (el framework, la base de datos, la interfaz web…).

### La regla de dependencia

La idea central es que **el código solo puede depender de capas más internas**:

```mermaid
flowchart LR
    I["Infrastructure<br/>(detalles técnicos)"] --> A["Application<br/>(casos de uso)"] --> D["Domain<br/>(negocio)"]
```

- `domain` no importa nada de `application` ni de `infraestructure`.
- `application` solo conoce `domain`.
- `infraestructure` conoce las otras dos y es la única capa que depende de Spring Web, MapStruct, etc.

### Inversión de dependencias

¿Cómo guarda datos un caso de uso si no puede depender de la infraestructura? Mediante una **interfaz definida en el dominio** que la infraestructura implementa:

```mermaid
flowchart LR
    U[CreatePokemonUseCase<br/>application] -->|usa| R[[PokemonRepository<br/>interfaz en domain]]
    M[PokemonRepositoryMockImpl<br/>infraestructure] -.->|implementa| R
```

El caso de uso trabaja con `PokemonRepository` sin saber si detrás hay un `Map` en memoria (como ahora) o una base de datos real. Para cambiar el almacenamiento solo habría que crear otra implementación; los casos de uso no se tocarían.

## 3. Vertical Slicing

En una organización "horizontal" tradicional, el código se agrupa por tipo técnico (`controllers/`, `services/`, `repositories/`…), de modo que una sola funcionalidad queda repartida por todo el proyecto.

Con **Vertical Slicing** se agrupa por funcionalidad: **todo lo relacionado con los Pokémon vive dentro del paquete `pokemon`**, desde el controlador hasta el modelo.

| Organización horizontal | Vertical Slicing (la nuestra) |
|---|---|
| `controllers/PokemonController` | `pokemon/infraestructure/web/.../PokemonController` |
| `services/PokemonService` | `pokemon/application/service/...` |
| `models/Pokemon` | `pokemon/domain/model/Pokemon` |
| Para añadir "Entrenador" hay que tocar todas las carpetas. | Para añadir "Entrenador" se crea el paquete `entrenador` sin tocar `pokemon`. |

### El slice `common`

Hay aspectos que no pertenecen a ninguna funcionalidad concreta, como la **gestión de errores**. Para no duplicarla en cada *slice* ni hacer que unos *slices* dependan de otros, existe el *slice* `common`, que contiene el `GlobalExceptionHandler`. Más información en [Gestión de errores](gestion-errores.md).

## 4. Las capas en detalle

### 4.1. Domain — el núcleo

Contiene **el modelo de negocio y los contratos** que necesita. No depende de Spring (solo usamos Lombok para reducir código repetitivo).

| Clase | Descripción |
|---|---|
| `model/Pokemon` | Entidad principal: `id`, `nombre`, `tipo`, `foto`, `precio`, `createdAt`. |
| `repository/CRUDRepository<T, ID>` | Interfaz genérica con las operaciones básicas: `save`, `getAll`, `getById`, `deleteById`. |
| `repository/PokemonRepository` | Extiende `CRUDRepository<Pokemon, Integer>` y añade `getByName`. |
| `error/.../EntityNotFoundException` | Excepción genérica "entidad no encontrada". |
| `error/.../PokemonNotFoundException` | Especialización para Pokémon. |

### 4.2. Application — los casos de uso

Define **qué puede hacer el usuario** con el sistema. Se compone de tres piezas:

| Pieza | Función | Clases |
|---|---|---|
| **Command** | Objeto que transporta los datos de entrada de una operación. Es inmutable. | `CreatePokemonCommand`, `EditPokemonCommand` |
| **UseCase** | Contiene la lógica de la operación. Es una clase Java normal, sin anotaciones de Spring. | `CreatePokemonUseCase`, `FindPokemonUseCase`, `EditPokemonUseCase`, `DeletePokemonUseCase` |
| **Service** | Punto de entrada que usa el controlador. Es un `@Service` de Spring que delega en el UseCase. | `CreatePokemonService`, `ListPokemonService`, `EditPokemonService`, `DeletePokemonService` |

**¿Por qué separar Service y UseCase?** El UseCase es lógica pura e independiente de Spring, por lo que se puede reutilizar y probar sin levantar el framework. El Service actúa de "puerta" entre Spring y el caso de uso, y es el lugar donde añadir en el futuro aspectos técnicos como las transacciones.

### 4.3. Infrastructure — los detalles técnicos

Conecta la aplicación con el exterior.

| Paquete | Contenido |
|---|---|
| `web/mvc/controller` | `PokemonController`: recibe las peticiones HTTP y devuelve las respuestas. |
| `web/mvc/dto` | `PokemonRequest` (entrada) y `PokemonResponse` (salida), definidos como `record`. |
| `web/validation` | Anotación `@NombradoPokemon` y su validador. |
| `mapper` | `PokemonMapper`, generado con MapStruct. |
| `db/repository/mock` | `PokemonRepositoryMockImpl` (repositorio en memoria) y `PokemonFactory` (datos de ejemplo). |
| `config` | `PokemonConfig`: registra los UseCases como *beans* de Spring. |

## 5. Patrones y técnicas utilizadas

### Patrón Command

Los datos de entrada de cada operación se encapsulan en un objeto (`CreatePokemonCommand`, `EditPokemonCommand`). Así, la capa de aplicación **no depende de los DTO web**: el controlador recibe un `PokemonRequest`, el *mapper* lo convierte en un comando y es el comando lo que viaja hacia los casos de uso.

Los comandos usan `@Accessors(fluent = true)` de Lombok, por lo que se accede a sus datos con `comando.nombre()` en lugar de `comando.getNombre()`, con un estilo similar al de los `record`.

### Patrón DTO

`PokemonRequest` y `PokemonResponse` definen el **contrato de la API**, separado del modelo interno. Gracias a ello:

- El cliente no puede enviar campos que no debe controlar (`id`, `createdAt`).
- Podemos cambiar el modelo interno sin romper la API.

### Patrón Repository

Abstrae el acceso a los datos detrás de una interfaz (ver [Repositorios](repositorios.md)).

### Patrón Builder

`Pokemon` usa `@Builder` de Lombok, lo que permite crear objetos de forma legible:

```java
Pokemon pokemon = Pokemon.builder()
        .nombre(comando.nombre())
        .tipo(comando.tipo())
        .foto(comando.foto())
        .precio(comando.precio())
        .createdAt(LocalDateTime.now())
        .build();
```

### Inyección de dependencias y configuración de beans

Spring crea y conecta los objetos automáticamente:

- Las clases con `@Service`, `@Repository`, `@RestController`, `@RestControllerAdvice` o `@Mapper(componentModel = "spring")` se registran solas.
- Los **UseCases no llevan anotaciones de Spring** (para mantener la capa de aplicación limpia), así que se registran manualmente en `PokemonConfig` con `@Bean`:

```java
@Configuration
@RequiredArgsConstructor
public class PokemonConfig {

    private final PokemonRepository pokemonRepository;

    @Bean
    public CreatePokemonUseCase createPokemonUseCase(){
        return new CreatePokemonUseCase(pokemonRepository);
    }
    // ... igual para Find, Edit y Delete
}
```

La inyección se hace siempre **por constructor**, generado con `@RequiredArgsConstructor` de Lombok.

```mermaid
flowchart LR
    Repo[PokemonRepositoryMockImpl<br/>@Repository] --> Config[PokemonConfig<br/>@Bean]
    Config --> UC[UseCases]
    UC --> Serv[Services<br/>@Service]
    Serv --> Ctrl[PokemonController<br/>@RestController]
    Map[PokemonMapper<br/>@Mapper] --> Ctrl
```

## 6. Recorrido completo de una petición

Ejemplo: modificar el Pokémon con id `1` (`PUT /api/v1/pokemons/1`).

```mermaid
sequenceDiagram
    actor C as Cliente
    participant PC as PokemonController
    participant M as PokemonMapper
    participant S as EditPokemonService
    participant U as EditPokemonUseCase
    participant R as PokemonRepository
    participant G as GlobalExceptionHandler

    C->>PC: PUT /api/v1/pokemons/1 + JSON
    Note over PC: @Valid valida el PokemonRequest
    PC->>M: toCommand(1, request)
    M-->>PC: EditPokemonCommand
    PC->>S: update(command)
    S->>U: update(command)
    U->>R: getById(1)
    alt El Pokémon existe
        R-->>U: Optional con Pokemon
        U->>R: save(pokemon modificado)
        U-->>PC: Pokemon
        PC-->>C: 200 OK + PokemonResponse
    else No existe
        R-->>U: Optional vacío
        U--)G: throw PokemonNotFoundException
        G-->>C: 404 Not Found (ProblemDetail)
    end
```

| Paso | Capa | Qué ocurre |
|---|---|---|
| 1 | Infrastructure | Jackson convierte el JSON en `PokemonRequest` y Bean Validation lo valida. |
| 2 | Infrastructure | El *mapper* crea un `EditPokemonCommand` con el id de la URL y los datos del cuerpo. |
| 3 | Application | El servicio delega en el caso de uso. |
| 4 | Application → Domain | El caso de uso busca el Pokémon a través de la interfaz `PokemonRepository`. |
| 5 | Domain → common | Si no existe, se lanza `PokemonNotFoundException` y `GlobalExceptionHandler` responde `404 Not Found`. |
| 6 | Infrastructure | Se guarda el Pokémon, se convierte en `PokemonResponse` y Jackson lo devuelve como JSON. |

## 7. Ventajas que nos ha aportado

Durante el desarrollo hemos comprobado en la práctica estas ventajas:

- **Migración a REST sin tocar el negocio:** al pasar de páginas HTML a una API REST solo cambió el controlador (y la gestión de errores); `domain` y `application` quedaron intactos.
- **Cambio de mapper sin efectos colaterales:** sustituir el *mapper* manual por MapStruct solo afectó a la clase del *mapper*.
- **Repositorio intercambiable:** el paso de una lista fija a un repositorio en memoria no afectó al controlador, y una futura base de datos tampoco lo hará.
- **Trabajo en paralelo:** al estar cada capa y cada operación en clases separadas, varios miembros del equipo pudieron trabajar a la vez con pocos conflictos en Git.
