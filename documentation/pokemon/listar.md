# Listar Pokémon — GET

[← Volver al README](../../README.md)

Devuelve todos los Pokémon almacenados en el repositorio.

| | |
|---|---|
| **Ruta** | `GET /api/v1/pokemons` |
| **Cuerpo de la petición** | — |
| **Respuesta correcta** | `200 OK` + lista de `PokemonResponse` en JSON |
| **Clases implicadas** | `PokemonController` → `ListPokemonService` → `FindPokemonUseCase` → `PokemonRepository` |

---

## Cómo probarlo

1. Arrancar la aplicación (`StoreApplication.java` o `./mvnw spring-boot:run`).
2. Abrir <http://localhost:8080/api/v1/pokemons> en el navegador, o ejecutar:

```bash
curl -i http://localhost:8080/api/v1/pokemons
```

### Respuesta esperada

```http
HTTP/1.1 200
Content-Type: application/json
```

```json
[
  { "id": 1, "nombre": "Bulbasaur",  "tipo": "Planta", "foto": "1", "precio": 10.0, "createdAt": "2026-12-01T18:30:12.345678" },
  { "id": 2, "nombre": "Charmander", "tipo": "Fuego",  "foto": "2", "precio": 10.0, "createdAt": "2026-12-01T18:30:12.345712" },
  { "id": 3, "nombre": "Squirtle",   "tipo": "Agua",   "foto": "3", "precio": 10.0, "createdAt": "2026-12-01T18:30:12.345740" }
]
```

> 📷 **[IMAGEN PENDIENTE — `documentation/pokemon/images/rest-listar.png`]**
> Captura de la respuesta JSON de `GET http://localhost:8080/api/v1/pokemons` (Postman, Thunder Client o navegador) con los tres Pokémon de ejemplo.

## Cómo funciona

```mermaid
sequenceDiagram
    actor C as Cliente
    participant PC as PokemonController
    participant S as ListPokemonService
    participant U as FindPokemonUseCase
    participant R as PokemonRepository

    C->>PC: GET /api/v1/pokemons
    PC->>S: listarPokemons()
    S->>U: findAll()
    U->>R: getAll()
    R-->>U: List<Pokemon>
    U-->>PC: List<Pokemon>
    Note over PC: stream().map(pokemonMapper::toResponse)
    PC-->>C: 200 OK + JSON
```

1. **`PokemonController.allPokemon()`** atiende `GET` sobre la ruta base del controlador.
2. **`ListPokemonService`** delega en **`FindPokemonUseCase.findAll()`**.
3. El caso de uso pide la lista al **`PokemonRepository`** y la devuelve. Si no hay ningún Pokémon, la lista está vacía y el cliente recibe `[]` con `200 OK`: una colección vacía no es un error.
4. El controlador transforma cada `Pokemon` en `PokemonResponse` con el *mapper* y devuelve `ResponseEntity.ok(...)`.
5. **Jackson** convierte la lista en un *array* JSON.

```java
@GetMapping
public ResponseEntity<List<PokemonResponse>> allPokemon() {
    List<PokemonResponse> pokemons = listPokemonService.listarPokemons()
            .stream()
            .map(pokemonMapper::toResponse)
            .toList();
    return ResponseEntity.ok(pokemons);
}
```

## Evolución de esta funcionalidad

| Versión | Cambio |
|---|---|
| **1. Lista estática** | `FindPokemonUseCase` creaba directamente tres Pokémon con el *builder* y los devolvía. |
| **2. Repositorio** | Los datos pasan a `PokemonFactory` y se consultan a través de `PokemonRepository` (ver [Repositorios](../repositorios.md)). |
| **3. MVC con HTML** | El controlador (`@Controller` + `@ResponseBody`) construía una página HTML con un `StringBuilder` y un bucle `for-each`. Ruta: `GET /pokemons`. |
| **4. REST** | `@RestController` devuelve una lista de `PokemonResponse` que Jackson convierte a JSON. Ruta: `GET /api/v1/pokemons`. |
| **5. Corrección (actual)** | `FindPokemonUseCase` ya no lanza una excepción cuando no hay Pokémon: devuelve la lista vacía (`[]`), que es lo correcto en REST. |

### Versión MVC (histórica)

Antes de la migración a REST, el listado se mostraba como página HTML en <http://localhost:8080/pokemons>:

<img src="./images/listaPokemons.png" alt="Listado en HTML (versión MVC)">
