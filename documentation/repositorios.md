# Repositorios

[← Volver al README](../README.md)

El **patrón Repository** separa la lógica de negocio de la forma en que se guardan los datos. Los casos de uso piden y guardan Pokémon a través de una interfaz, sin saber si detrás hay una lista en memoria, un fichero o una base de datos.

---

## Estructura

```mermaid
classDiagram
    direction LR
    class CRUDRepository~T, ID~ {
        <<interface>>
        +save(T t) T
        +getAll() List~T~
        +getById(ID id) Optional~T~
        +deleteById(ID id) void
    }
    class PokemonRepository {
        <<interface>>
        +getByName(String name) Optional~Pokemon~
    }
    class PokemonRepositoryMockImpl {
        <<@Repository>>
        -Map~Integer, Pokemon~ pokemons
        -obtenerSiguienteId() int
    }
    class PokemonFactory {
        +getDemoData()$ Map~Integer, Pokemon~
    }
    CRUDRepository <|-- PokemonRepository
    PokemonRepository <|.. PokemonRepositoryMockImpl
    PokemonRepositoryMockImpl ..> PokemonFactory : datos iniciales
```

| Clase | Capa | Función |
|---|---|---|
| `CRUDRepository<T, ID>` | domain | Interfaz **genérica** con las cuatro operaciones básicas. Sirve para cualquier entidad futura (`CRUDRepository<Entrenador, Integer>`…). |
| `PokemonRepository` | domain | Interfaz específica de Pokémon. Hereda el CRUD y añade `getByName`. |
| `PokemonRepositoryMockImpl` | infraestructure | Implementación en memoria con un `Map<Integer, Pokemon>`. |
| `PokemonFactory` | infraestructure | Genera los tres Pokémon de ejemplo con los que arranca la aplicación. |

> **Clave de la arquitectura:** las **interfaces** están en `domain` y la **implementación** en `infraestructure`. Así se cumple la regla de dependencia de Clean Architecture (ver [Arquitectura](arquitectura.md#inversión-de-dependencias)).

## Operaciones

| Método | Qué hace | Detalle |
|---|---|---|
| `save(Pokemon)` | Crea o actualiza | Si el `id` es `0`, es un Pokémon nuevo y se le asigna el siguiente id; si no, sobrescribe el existente con ese id. |
| `getAll()` | Devuelve todos | Devuelve una **copia** (`new ArrayList<>(...)`) para que nadie modifique el `Map` interno desde fuera. |
| `getById(id)` | Busca por id | Devuelve un `Optional<Pokemon>`: vacío si no existe. Obliga a quien lo usa a tratar el caso "no encontrado". |
| `deleteById(id)` | Elimina por id | Quita la entrada del `Map`. |
| `getByName(nombre)` | Busca por nombre | Recorre los valores y devuelve el primero cuyo nombre coincide. |

### ¿Por qué `Optional`?

`getById` no devuelve `null` cuando no encuentra nada, sino un `Optional` vacío. Así el caso de uso tiene que decidir qué hacer explícitamente, por ejemplo lanzar una excepción:

```java
Optional<Pokemon> resultado = pokemonRepository.getById(id);
if(resultado.isEmpty()){
    throw new PokemonNotFoundException();
}
```

### Generación de ids

`obtenerSiguienteId()` recorre los Pokémon guardados y devuelve el id del último más uno. Funciona porque se usa un `LinkedHashMap`, que **mantiene el orden de inserción**.

### Datos de ejemplo

`PokemonFactory.getDemoData()` carga tres Pokémon al arrancar:

| id | nombre | tipo | precio |
|---|---|---|---|
| 1 | Bulbasaur | Planta | 10 |
| 2 | Charmander | Fuego | 10 |
| 3 | Squirtle | Agua | 10 |

## Cómo se conecta con el resto

`PokemonRepositoryMockImpl` lleva `@Repository`, así que Spring lo registra como *bean*. `PokemonConfig` lo recibe por constructor y se lo pasa a cada UseCase:

```java
@Bean
public FindPokemonUseCase findPokemonUseCase() {
    return new FindPokemonUseCase(pokemonRepository);
}
```

Los UseCases solo conocen el tipo `PokemonRepository` (la interfaz), nunca `PokemonRepositoryMockImpl`.

## Evolución

| Antes | Después |
|---|---|
| `FindPokemonUseCase` creaba los tres Pokémon a mano cada vez que se llamaba. | Los datos viven en un repositorio y los casos de uso los consultan a través de la interfaz. |
| Crear, editar o eliminar no persistían nada entre peticiones. | Los cambios se mantienen mientras la aplicación está en marcha. |

## Próximo paso

Para usar una base de datos real bastaría con crear otra implementación de `PokemonRepository` (por ejemplo, con Spring Data JPA) y registrarla en lugar del *mock*. **Ni los casos de uso ni el controlador tendrían que cambiar.**
