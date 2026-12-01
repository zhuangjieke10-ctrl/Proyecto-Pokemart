# Modificar Pokémon — PUT

[← Volver al README](../../README.md)

Sustituye los datos de un Pokémon existente. El **id** viaja en la URL y los **nuevos datos** en el cuerpo JSON.

| | |
|---|---|
| **Ruta** | `PUT /api/v1/pokemons/{id}` |
| **Cuerpo de la petición** | `PokemonRequest` en JSON |
| **Respuesta correcta** | `200 OK` + `PokemonResponse` actualizado |
| **Respuesta con datos inválidos** | `400 Bad Request` |
| **Si el id no existe** | `404 Not Found` (`PokemonNotFoundException`) |
| **Clases implicadas** | `PokemonController` → `PokemonMapper` → `EditPokemonService` → `EditPokemonUseCase` → `PokemonRepository` |

---

## Cómo probarlo

```bash
curl -i -X PUT http://localhost:8080/api/v1/pokemons/1 \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Ivysaur","tipo":"Planta","foto":"https://ejemplo.com/ivysaur.png","precio":45}'
```

### Respuesta esperada

```http
HTTP/1.1 200
Content-Type: application/json
```

```json
{
  "id": 1,
  "nombre": "Ivysaur",
  "tipo": "Planta",
  "foto": "https://ejemplo.com/ivysaur.png",
  "precio": 45.0,
  "createdAt": "2026-12-01T18:30:12.345678"
}
```

Observa que `createdAt` **no cambia**: el caso de uso solo modifica `nombre`, `tipo`, `foto` y `precio`.

Para comprobar el cambio, volver a listar: <http://localhost:8080/api/v1/pokemons>.

> 📷 **[IMAGEN PENDIENTE — `documentation/pokemon/images/rest-editar.png`]**
> Captura de Postman/Thunder Client con la petición `PUT http://localhost:8080/api/v1/pokemons/1`, el cuerpo JSON enviado y la respuesta `200 OK` con el Pokémon modificado.

### Si el id no existe

```bash
curl -i -X PUT http://localhost:8080/api/v1/pokemons/99 \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Mew","tipo":"Psiquico","foto":"","precio":99}'
```

```json
{
  "type": "about:blank",
  "title": "Recurso no encontrado",
  "status": 404,
  "detail": "Pokemon con id 99 no se encuentra",
  "instance": "/api/v1/pokemons/99",
  "timestamp": "2026-12-01T18:45:10.123456"
}
```

## Cómo funciona

```mermaid
sequenceDiagram
    actor C as Cliente
    participant PC as PokemonController
    participant M as PokemonMapper
    participant U as EditPokemonUseCase
    participant R as PokemonRepository

    C->>PC: PUT /api/v1/pokemons/1 + JSON
    Note over PC: @PathVariable id + @Valid @RequestBody
    PC->>M: toCommand(id, request)
    M-->>PC: EditPokemonCommand
    PC->>U: update(command) (a través de EditPokemonService)
    U->>R: getById(id)
    alt Existe
        Note over U: setNombre, setTipo, setFoto, setPrecio
        U->>R: save(pokemon)
        U-->>PC: Pokemon
        PC-->>C: 200 OK + JSON
    else No existe
        U--)PC: throw PokemonNotFoundException(id)
        Note over PC: GlobalExceptionHandler → 404 Not Found
    end
```

1. **`@PathVariable int id`** recoge el id de la URL y **`@Valid @RequestBody`** recibe y valida los nuevos datos.
2. El *mapper* combina ambos en un `EditPokemonCommand` con `toCommand(int id, PokemonRequest request)`. Con `@Mapping(source = "id", target = "id")` se indica a MapStruct que el `id` sale del parámetro y el resto de campos del *request* (ver [MapStruct](../mapstruct.md)).
3. **`EditPokemonUseCase`** busca el Pokémon con `getById()`, que devuelve un `Optional`:
   - Vacío → `PokemonNotFoundException(id)`, que `GlobalExceptionHandler` convierte en `404 Not Found`.
   - Con valor → se actualizan los campos y se guarda con `save()`. Como el `id` no es `0`, el repositorio **sobrescribe** el registro existente en lugar de crear uno nuevo.

## Evolución de esta funcionalidad

| Versión | Cambio |
|---|---|
| **1. Primera versión** | `PUT /pokemons/{id}` modificando solo `foto` y `precio`. |
| **2. Repositorio y excepciones** | Se añaden `nombre` y `tipo` como campos editables y la excepción `PokemonNotFoundException`. |
| **3. Validación** | Se añade `@Valid` al cuerpo de la petición. |
| **4. REST** | Ruta `/api/v1/pokemons/{id}` y respuesta con `ResponseEntity.ok(...)`. |
| **5. Corrección (actual)** | Un id inexistente devuelve `404 Not Found` con el id en el mensaje (antes llegaba al manejador genérico y devolvía `500`). |

### Versión MVC (histórica)

Resultado de la modificación visto en el antiguo listado HTML (Pokémon 1 renombrado a `cambiado`):

<img src="./images/modificacionPokemon.png" alt="Modificación vista en el listado HTML">
