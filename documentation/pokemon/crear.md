# Crear Pokémon — POST

[← Volver al README](../../README.md)

Da de alta un Pokémon nuevo a partir de los datos enviados en JSON.

| | |
|---|---|
| **Ruta** | `POST /api/v1/pokemons` |
| **Cuerpo de la petición** | `PokemonRequest` en JSON |
| **Respuesta correcta** | `201 Created` + cabecera `Location` + `PokemonResponse` |
| **Respuesta con datos inválidos** | `400 Bad Request` (ver [Validaciones](../validaciones.md)) |
| **Clases implicadas** | `PokemonController` → `PokemonMapper` → `CreatePokemonService` → `CreatePokemonUseCase` → `PokemonRepository` |

---

## Cómo probarlo

```bash
curl -i -X POST http://localhost:8080/api/v1/pokemons \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Pikachu","tipo":"Electrico","foto":"https://ejemplo.com/pikachu.png","precio":35.5}'
```

### Respuesta esperada

```http
HTTP/1.1 201
Location: http://localhost:8080/api/v1/pokemons/4
Content-Type: application/json
```

```json
{
  "id": 4,
  "nombre": "Pikachu",
  "tipo": "Electrico",
  "foto": "https://ejemplo.com/pikachu.png",
  "precio": 35.5,
  "createdAt": "2026-12-01T18:35:40.112233"
}
```

> 📷 **[IMAGEN PENDIENTE — `documentation/pokemon/images/rest-crear.png`]**
> Captura de Postman/Thunder Client con la petición `POST http://localhost:8080/api/v1/pokemons`: el cuerpo JSON enviado, el estado `201 Created`, la pestaña de cabeceras mostrando `Location` y el JSON de respuesta.

### Ejemplo con datos inválidos

```bash
curl -i -X POST http://localhost:8080/api/v1/pokemons \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Mr Mime","tipo":"","precio":150}'
```

Devuelve `400 Bad Request` en formato `ProblemDetail`, indicando que el nombre contiene espacios, que el tipo está vacío y que el precio supera 100 (ejemplo completo en [Gestión de errores](../gestion-errores.md#formato-de-respuesta-problemdetail-rfc-9457)).

> 📷 **[IMAGEN PENDIENTE — `documentation/pokemon/images/rest-crear-error.png`]**
> Captura de la petición anterior (nombre con espacio, tipo vacío y precio 150) mostrando el `400 Bad Request` y los mensajes de error.

## Cómo funciona

```mermaid
sequenceDiagram
    actor C as Cliente
    participant PC as PokemonController
    participant M as PokemonMapper
    participant S as CreatePokemonService
    participant U as CreatePokemonUseCase
    participant R as PokemonRepository

    C->>PC: POST /api/v1/pokemons + JSON
    Note over PC: @Valid @RequestBody PokemonRequest
    PC->>M: toCommand(request)
    M-->>PC: CreatePokemonCommand
    PC->>S: createPokemon(command)
    S->>U: create(command)
    Note over U: Pokemon.builder()...createdAt(now)
    U->>R: save(pokemon)
    Note over R: asigna el siguiente id
    R-->>PC: Pokemon
    PC->>M: toResponse(pokemon)
    PC-->>C: 201 Created + Location + JSON
```

1. **Jackson** convierte el JSON en un `PokemonRequest` (`@RequestBody`).
2. **`@Valid`** comprueba las reglas de validación. Si alguna falla, la petición se corta aquí con un `400`.
3. **`PokemonMapper.toCommand()`** transforma el DTO en un `CreatePokemonCommand`.
4. **`CreatePokemonUseCase`** construye el `Pokemon` con el *builder*, le asigna la fecha de creación y lo guarda.
5. El **repositorio** detecta que el `id` vale `0` (Pokémon nuevo) y le asigna el siguiente número disponible.
6. El controlador construye la URL del nuevo recurso y responde con `201 Created`:

```java
URI location = ServletUriComponentsBuilder
        .fromCurrentRequest()
        .path("/{id}")
        .buildAndExpand(pokemon.getId())
        .toUri();

return ResponseEntity.created(location).body(response);
```

> **¿Por qué `201` y `Location`?** En REST, crear un recurso debe responder `201 Created` e indicar en la cabecera `Location` dónde se encuentra el recurso nuevo, para que el cliente pueda consultarlo después.

## Evolución de esta funcionalidad

| Versión | Cambio |
|---|---|
| **1. MVC con formulario** | Formulario HTML (`formulario-crear-pokemon.html`) que enviaba los datos a `POST /pokemons` como `application/x-www-form-urlencoded`. El controlador respondía con una página HTML. |
| **2. Validación** | Se añade `@Valid` y las anotaciones de validación en `PokemonRequest`. |
| **3. REST** | Se reciben los datos en JSON con `@RequestBody` y se responde `201 Created` con el recurso en JSON. |
| **4. Formulario adaptado (actual)** | El formulario HTML envía JSON con `fetch` a la nueva ruta. |

### Versión MVC (histórica)

Formulario de creación (<http://localhost:8080/formulario-crear-pokemon.html>):

![Formulario de creación](images/formulario.png)

Página devuelta tras crear el Pokémon:

![Resultado tras crear un Pokémon](images/formularioCompleto.png)

## Formulario HTML adaptado a REST (actual)

Tras la migración, el formulario antiguo dejó de funcionar: enviaba los datos como formulario a `/pokemons`, mientras que la API espera **JSON** en `/api/v1/pokemons`. Lo hemos adaptado para que, en lugar del envío normal del navegador, use **`fetch`** desde JavaScript:

```javascript
const respuesta = await fetch('/api/v1/pokemons', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(pokemon)
});
```

El formulario sigue en <http://localhost:8080/formulario-crear-pokemon.html> y ahora muestra debajo el código de estado y el JSON que devuelve la API (el Pokémon creado o los errores de validación).

> 📷 **[IMAGEN PENDIENTE — `documentation/pokemon/images/formulario-rest-crear.png`]**
> Captura de `formulario-crear-pokemon.html` después de crear un Pokémon, mostrando el estado `201 - Pokemon creado` y el JSON de respuesta.
