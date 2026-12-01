# Eliminar Pokémon — DELETE

[← Volver al README](../../README.md)

Elimina el Pokémon indicado en la URL.

| | |
|---|---|
| **Ruta** | `DELETE /api/v1/pokemons/{id}` |
| **Cuerpo de la petición** | — |
| **Respuesta correcta** | `204 No Content` (sin cuerpo) |
| **Si el id no existe** | `404 Not Found` (`PokemonNotFoundException`) |
| **Clases implicadas** | `PokemonController` → `DeletePokemonService` → `DeletePokemonUseCase` → `PokemonRepository` |

---

## Cómo probarlo

```bash
curl -i -X DELETE http://localhost:8080/api/v1/pokemons/2
```

### Respuesta esperada

```http
HTTP/1.1 204
```

Si después se lista (<http://localhost:8080/api/v1/pokemons>), Charmander (id `2`) ya no aparece.

> 📷 **[IMAGEN PENDIENTE — `documentation/pokemon/images/rest-eliminar.png`]**
> Captura de Postman/Thunder Client con la petición `DELETE http://localhost:8080/api/v1/pokemons/2` y la respuesta `204 No Content`. Opcional: una segunda captura del listado donde ya no aparece el Pokémon 2.

Si el id no existe (por ejemplo, al repetir la petición), la respuesta es `404 Not Found` con el detalle `"Pokemon con id 2 no se encuentra"`.

## Formulario HTML

También se puede eliminar desde <http://localhost:8080/formulario-eliminar-pokemon.html>: se introduce el id y el formulario envía la petición `DELETE` con `fetch`, mostrando el resultado (`204 - Pokemon 2 eliminado` o el error `404`).

```javascript
const respuesta = await fetch('/api/v1/pokemons/' + id, { method: 'DELETE' });
```

> 📷 **[IMAGEN PENDIENTE — `documentation/pokemon/images/formulario-rest-eliminar.png`]**
> Captura de `formulario-eliminar-pokemon.html` tras eliminar un Pokémon (mensaje `204 - Pokemon 2 eliminado`). Opcional: otra con un id inexistente mostrando el `404`.

## Cómo funciona

```mermaid
sequenceDiagram
    actor C as Cliente
    participant PC as PokemonController
    participant S as DeletePokemonService
    participant U as DeletePokemonUseCase
    participant R as PokemonRepository

    C->>PC: DELETE /api/v1/pokemons/2
    PC->>S: delete(2)
    S->>U: delete(2)
    U->>R: getById(2)
    alt Existe
        U->>R: deleteById(2)
        PC-->>C: 204 No Content
    else No existe
        U--)PC: throw PokemonNotFoundException(id)
        Note over PC: GlobalExceptionHandler → 404 Not Found
    end
```

1. **`@DeleteMapping("/{id}")`** y **`@PathVariable int id`** recogen el id de la URL.
2. **`DeletePokemonUseCase`** comprueba primero que el Pokémon existe con `getById()`. Si no existe, lanza `PokemonNotFoundException(id)`, que se convierte en un `404 Not Found`; así no se "elimina" en silencio algo que no estaba.
3. Si existe, llama a `deleteById()`, que lo quita del `Map` en memoria.
4. El controlador responde con `ResponseEntity.noContent().build()`.

> **¿Por qué `204 No Content`?** La operación ha ido bien, pero no hay nada que devolver: el recurso ya no existe.

## Evolución de esta funcionalidad

| Versión | Cambio |
|---|---|
| **1. Primera versión** | `DELETE /pokemons/{id}` probado con `curl` y, como alternativa, con un formulario HTML. |
| **2. Repositorio y excepciones** | El caso de uso pasa a usar el repositorio y a lanzar `PokemonNotFoundException`. |
| **3. REST** | Ruta `/api/v1/pokemons/{id}`. |
| **4. Corrección (actual)** | Un id inexistente devuelve `404` y el formulario HTML envía el `DELETE` con `fetch` a la nueva ruta. |

### Versión MVC (histórica): eliminar desde un formulario HTML

Los formularios HTML solo admiten `GET` y `POST`. Para poder enviar un `DELETE` se usó el **`HiddenHttpMethodFilter`** de Spring, activado en `application.properties`:

```properties
spring.mvc.hiddenmethod.filter.enabled=true
```

El formulario (`formulario-eliminar-pokemon.html`) envía un `POST` con un campo oculto `_method=DELETE`, y el filtro lo transforma en una petición `DELETE` antes de llegar al controlador:

```html
<form id="deleteForm" method="POST"
      onsubmit="this.action='/pokemons/' + document.getElementById('pokemonId').value;">
    <input type="hidden" name="_method" value="DELETE">
    <input type="number" id="pokemonId" required>
    <button type="submit">Eliminar Pokemon</button>
</form>
```

<img src="./images/formularioeliminar.png" alt="Formulario de eliminación">

Tras la migración a REST, este mecanismo se sustituyó por `fetch`, que sí puede enviar `DELETE` directamente (ver [Formulario HTML](#formulario-html)).
