# Gestión de errores

[← Volver al README](../README.md)

Cuando algo falla (datos inválidos, un Pokémon que no existe, un error inesperado…), la aplicación debe responder con un **código HTTP adecuado y un mensaje claro**, en lugar de mostrar una traza de Java. Para ello centralizamos el tratamiento de excepciones en el *slice* `common`.

---

## El slice `common`

La gestión de errores no pertenece a ninguna funcionalidad concreta: la necesitan todas. Por eso no está dentro de `pokemon`, sino en un *slice* compartido. Así:

- No se duplica el código en cada *slice*.
- Los *slices* no dependen unos de otros (`pokemon` no tiene que conocer a un futuro `entrenador`).

```mermaid
flowchart LR
    P[Slice pokemon] -- excepciones --> E
    T["Slice entrenador<br/>(futuro)"] -. excepciones .-> E
    E["Slice common<br/>GlobalExceptionHandler"] --> R[Respuesta de error<br/>ProblemDetail]
```

```text
common/infraestructure/web/error/
├── ApiError.java                 # Catálogo de errores
├── GlobalExceptionHandler.java   # Captura las excepciones de toda la aplicación
└── CustomResponse.java           # Respuesta de error de la versión MVC (sin uso actualmente)
```

## Excepciones del dominio

El dominio define sus propias excepciones para expresar errores de negocio:

```mermaid
classDiagram
    RuntimeException <|-- EntityNotFoundException
    EntityNotFoundException <|-- PokemonNotFoundException
    class EntityNotFoundException {
        +EntityNotFoundException(String entity)
        +EntityNotFoundException(String entity, int id)
    }
    class PokemonNotFoundException {
        +ENTIDAD = "Pokemon"
        +PokemonNotFoundException()
        +PokemonNotFoundException(int id)
    }
```

- **`EntityNotFoundException`** es genérica y genera mensajes como `"Pokemon no encontrado"` o `"Pokemon con id 7 no se encuentra"`. Se podrá reutilizar para otras entidades.
- **`PokemonNotFoundException`** la lanzan los casos de uso de editar y eliminar cuando no existe el id indicado, por ejemplo `new PokemonNotFoundException(id)`. `GlobalExceptionHandler` la convierte en un `404 Not Found`.

Al heredar de `RuntimeException` no hace falta declararlas con `throws`.

## `GlobalExceptionHandler`

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationExceptions(MethodArgumentNotValidException ex) { ... }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleMalformedRequest(HttpMessageNotReadableException ex) { ... }

    @ExceptionHandler(EntityNotFoundException.class)
    public ProblemDetail handleNotFound(EntityNotFoundException ex) { ... }

    @ExceptionHandler(NullPointerException.class)
    public ProblemDetail nullPointerHandler(NullPointerException nfe) { ... }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGenericException(Exception ex) { ... }
}
```

| Anotación | Función |
|---|---|
| `@RestControllerAdvice` | Hace que la clase intercepte las excepciones lanzadas por **cualquier controlador** de la aplicación y que lo que devuelve se escriba directamente en la respuesta (como JSON). |
| `@ExceptionHandler(X.class)` | Indica qué tipo de excepción trata cada método. Spring elige el manejador **más específico**: un `NullPointerException` va a su método y no al de `Exception`. |

### Excepciones tratadas

| Excepción | Cuándo ocurre | `ApiError` | Estado HTTP |
|---|---|---|---|
| `MethodArgumentNotValidException` | Falla la validación de `@Valid` | `VALIDATION` | `400 Bad Request` |
| `HttpMessageNotReadableException` | El cuerpo no es un JSON válido o un campo tiene un tipo incorrecto (por ejemplo `"precio": "caro"`) | `MALFORMED` | `400 Bad Request` |
| `EntityNotFoundException` (y sus hijas, como `PokemonNotFoundException`) | El id indicado no existe | `NOT_FOUND` | `404 Not Found` |
| `NullPointerException` | Error de programación (referencia nula) | `INTERNAL` | `500 Internal Server Error` |
| Excepciones propias de Spring (ruta inexistente, método no permitido…) | Por ejemplo `GET /api/v1/pokemonss` o `PATCH /api/v1/pokemons/1` | — | El que traen (`404`, `405`…) |
| `Exception` (cualquier otra) | Cualquier error no previsto | `GENERIC` | `500 Internal Server Error` |

Al capturar `EntityNotFoundException` (la clase padre), el manejador sirve también para las futuras excepciones de otras entidades, como un `EntrenadorNotFoundException`. En este caso, como `detail` se usa el mensaje de la propia excepción (`"Pokemon con id 99 no se encuentra"`), que es más concreto que el genérico.

### Excepciones propias de Spring

El manejador de `Exception` captura **todas** las excepciones, también las que Spring usa internamente para una ruta que no existe (`404`) o un método HTTP no soportado (`405`). Estas excepciones implementan la interfaz `ErrorResponse` y ya traen un `ProblemDetail` con el código correcto, así que el manejador genérico las devuelve tal cual en lugar de convertirlas en un `500`:

```java
@ExceptionHandler(Exception.class)
public ProblemDetail handleGenericException(Exception ex) {
    if(ex instanceof ErrorResponse errorResponse){
        return errorResponse.getBody();
    }
    return buildProblem(ApiError.GENERIC);
}
```

## `ApiError`: catálogo de errores

En lugar de repetir el estado HTTP y los textos en cada método, `ApiError` es un **enum** que agrupa, para cada tipo de error, su estado HTTP y el prefijo de sus mensajes:

```java
public enum ApiError {
    VALIDATION (HttpStatus.BAD_REQUEST,           "error.validation"),
    MALFORMED  (HttpStatus.BAD_REQUEST,           "error.malformed"),
    NOT_FOUND  (HttpStatus.NOT_FOUND,             "error.notfound"),
    INTERNAL   (HttpStatus.INTERNAL_SERVER_ERROR, "error.internal"),
    GENERIC    (HttpStatus.INTERNAL_SERVER_ERROR, "error.generic");
    // getStatus(), getTitleKey() -> prefijo + ".title", getDetailKey() -> prefijo + ".detail"
}
```

Los textos están en `messages.properties` y se leen con `MessageSource`, por lo que se pueden cambiar o traducir sin tocar código:

```properties
error.validation.title=Error de validación
error.validation.detail=La petición contiene datos inválidos

error.malformed.title=Peticion mal formada
error.malformed.detail=El cuerpo de la peticion no es un JSON valido o tiene campos con un tipo incorrecto

error.notfound.title=Recurso no encontrado
error.notfound.detail=El recurso solicitado no existe

error.internal.title=Error interno
error.internal.detail=Se ha producido un error interno en el servidor

error.generic.title=Error inesperado
error.generic.detail=Se ha producido un error inesperado
```

Para añadir un error nuevo basta con una línea en el enum y dos en `messages.properties`.

## Formato de respuesta: `ProblemDetail` (RFC 9457)

Todas las respuestas de error siguen el estándar **Problem Details for HTTP APIs** (RFC 9457), que Spring implementa con la clase `ProblemDetail`. Así cualquier cliente sabe interpretar los errores de la API.

El método auxiliar `buildProblem` construye la respuesta a partir del `ApiError`:

```java
private ProblemDetail buildProblem(ApiError error) {
    ProblemDetail pd = ProblemDetail.forStatusAndDetail(
            error.getStatus(), getMessage(error.getDetailKey()));
    pd.setTitle(getMessage(error.getTitleKey()));
    pd.setProperty("timestamp", LocalDateTime.now());
    return pd;
}
```

Ejemplo de respuesta para un error de validación (se añade la propiedad `errors` con los mensajes agrupados por campo):

```json
{
  "type": "about:blank",
  "title": "Error de validación",
  "status": 400,
  "detail": "La petición contiene datos inválidos",
  "instance": "/api/v1/pokemons",
  "timestamp": "2026-12-01T18:40:05.123456",
  "errors": {
    "nombre": ["No se permiten blancos ni saltos de línea en el nombre del pokemon"],
    "tipo":   ["El tipo del pokemon no puede estar vacío"],
    "precio": ["El precio del pokemon no puede ser superior a 100"]
  }
}
```

| Campo | Significado |
|---|---|
| `type` | URI que identifica el tipo de problema (`about:blank` si no se define). |
| `title` | Resumen del error. |
| `status` | Código HTTP. |
| `detail` | Explicación del error concreto. |
| `instance` | Ruta de la petición que falló. |
| `timestamp`, `errors` | Propiedades añadidas por nosotros con `setProperty`. |

Ejemplo de respuesta para un Pokémon que no existe (`DELETE /api/v1/pokemons/99`):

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

> 📷 **[IMAGEN PENDIENTE — `documentation/images/error-problemdetail.png`]**
> Captura de una respuesta de error en formato `ProblemDetail` (por ejemplo, un `POST` con datos inválidos) vista en Postman/Thunder Client.

## Prioridad entre manejadores

Un `@ExceptionHandler` declarado **dentro de un controlador** tiene prioridad sobre el de `@RestControllerAdvice` para las excepciones de ese controlador. Tras la migración a REST, `PokemonController` aún conservaba el manejador local de la versión MVC, que devolvía los errores de validación en HTML e impedía que se aplicara el global. Lo hemos eliminado: ahora **todos los errores se gestionan desde `common`** y el controlador solo contiene los *endpoints*.

## Evolución

| Versión | Cambio |
|---|---|
| **1. Manejo local** | Los errores de validación se trataban dentro de `PokemonController`, que devolvía una página HTML con la lista de errores. |
| **2. Slice `common` (MVC)** | Se crea `GlobalExceptionHandler` con `@ControllerAdvice`. Trata `NullPointerException` y devuelve una página HTML construida a partir de `CustomResponse` (fecha, estado y mensaje). |
| **3. REST** | Pasa a `@RestControllerAdvice`, devuelve `ProblemDetail` en JSON, se crea el enum `ApiError` y los textos se mueven a `messages.properties`. |
| **4. Corrección (actual)** | Se elimina el manejador local del controlador, se añaden `404 Not Found` (`EntityNotFoundException`) y `400` para JSON mal formado, y las excepciones propias de Spring conservan su código. |
