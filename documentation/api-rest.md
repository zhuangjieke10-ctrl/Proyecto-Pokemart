# API REST: migración, Jackson y referencia de endpoints

[← Volver al README](../README.md)

## Índice

1. [¿Qué es una API REST?](#1-qué-es-una-api-rest)
2. [Migración de MVC a REST](#2-migración-de-mvc-a-rest)
3. [Jackson: conversión Java ⇄ JSON](#3-jackson-conversión-java--json)
4. [Referencia de endpoints](#4-referencia-de-endpoints)
5. [Códigos de estado](#5-códigos-de-estado)
6. [Cómo probar la API](#6-cómo-probar-la-api)

---

## 1. ¿Qué es una API REST?

REST es un estilo para diseñar servicios web en el que:

- Todo gira en torno a **recursos** identificados por una URL (`/api/v1/pokemons`, `/api/v1/pokemons/3`).
- Las **operaciones** se expresan con los **métodos HTTP**: `GET` (leer), `POST` (crear), `PUT` (modificar), `DELETE` (eliminar).
- Los datos se intercambian en un formato estándar, normalmente **JSON**.
- El resultado se indica con **códigos de estado HTTP** (`200`, `201`, `204`, `400`, `404`, `500`…).
- Cada petición es **independiente** (*stateless*): el servidor no guarda estado del cliente entre peticiones.

| Operación | Método | URL | Éxito |
|---|---|---|---|
| Listar | `GET` | `/api/v1/pokemons` | `200 OK` |
| Crear | `POST` | `/api/v1/pokemons` | `201 Created` |
| Modificar | `PUT` | `/api/v1/pokemons/{id}` | `200 OK` |
| Eliminar | `DELETE` | `/api/v1/pokemons/{id}` | `204 No Content` |

## 2. Migración de MVC a REST

En las primeras prácticas el controlador devolvía **páginas HTML** generadas a mano y los datos llegaban desde **formularios**. En la migración la aplicación pasa a ser una **API** que cualquier cliente (una web en JavaScript, una app móvil, un programa Java…) puede consumir.

### Cambios realizados

| Aspecto | Antes (MVC) | Después (REST) |
|---|---|---|
| Anotación del controlador | `@Controller` + `@ResponseBody` en cada método | `@RestController` |
| Ruta base | `/pokemons` | `/api/v1/pokemons` |
| Entrada de datos al crear | Formulario HTML (`x-www-form-urlencoded`) | JSON con `@RequestBody` |
| Respuesta | HTML construido con `StringBuilder` / *text blocks* | Objetos `PokemonResponse` convertidos a JSON |
| Tipo de retorno | `String` | `ResponseEntity<...>` |
| Respuesta al crear | `200` con una página HTML | `201 Created` + cabecera `Location` |
| Errores | Página HTML | `ProblemDetail` en JSON (`@RestControllerAdvice`) |

```mermaid
flowchart LR
    subgraph Antes
        F[Formulario HTML] -->|form-urlencoded| C1["@Controller<br/>/pokemons"] -->|HTML| N[Navegador]
    end
    subgraph Después
        CL[Cualquier cliente] -->|JSON| C2["@RestController<br/>/api/v1/pokemons"] -->|JSON| CL
    end
```

### Decisiones de diseño

- **`@RestController`** equivale a `@Controller` + `@ResponseBody` en todos los métodos: lo que devuelve cada método se escribe directamente en el cuerpo de la respuesta.
- **`ResponseEntity`** permite controlar el código de estado y las cabeceras además del cuerpo (`ok()`, `created(uri)`, `noContent()`).
- **Prefijo `/api/v1`**: separa la API de otros recursos (páginas estáticas) y **versiona** la API. Si en el futuro hay cambios incompatibles, se puede publicar `/api/v2` sin romper a los clientes de la `v1`.
- **Nombres en plural** para las colecciones (`pokemons`) y el **id en la ruta** para un recurso concreto.

> **Lo que no cambió:** las capas `domain` y `application` quedaron intactas. La migración solo afectó a `infraestructure` (controlador) y a `common` (errores), lo que demuestra la utilidad de Clean Architecture (ver [Arquitectura](arquitectura.md#7-ventajas-que-nos-ha-aportado)).

## 3. Jackson: conversión Java ⇄ JSON

**Jackson** es la librería que convierte objetos Java en JSON (**serialización**) y JSON en objetos Java (**deserialización**). Viene incluida con `spring-boot-starter-webmvc` y Spring la usa automáticamente; no hemos tenido que configurar nada.

```mermaid
flowchart LR
    J1["JSON de la petición"] -- "deserialización<br/>(@RequestBody)" --> R[PokemonRequest]
    P[PokemonResponse] -- "serialización<br/>(valor de retorno)" --> J2["JSON de la respuesta"]
```

### Cómo empareja los campos

Jackson relaciona cada clave del JSON con el atributo del mismo nombre. Nuestros DTO son **`record`**, que Jackson soporta directamente usando su constructor:

```java
public record PokemonRequest(String nombre, String tipo, String foto, double precio) { }
public record PokemonResponse(int id, String nombre, String tipo, String foto,
                              double precio, LocalDateTime createdAt) { }
```

```json
{ "nombre": "Pikachu", "tipo": "Electrico", "foto": "...", "precio": 35.5 }
```

### Tipos

| Tipo Java | JSON |
|---|---|
| `String` | texto (`"Pikachu"`) |
| `int`, `double` | número (`4`, `35.5`) |
| `LocalDateTime` | texto en formato ISO-8601 (`"2026-12-01T18:30:12.345678"`) |
| `List<PokemonResponse>` | *array* (`[ {...}, {...} ]`) |

### `Content-Type`

- Las peticiones con cuerpo deben enviar la cabecera `Content-Type: application/json`; si no, Spring no sabe cómo leer el cuerpo.
- Las respuestas se devuelven con `Content-Type: application/json`.

## 4. Referencia de endpoints

URL base: `http://localhost:8080/api/v1/pokemons`

### `GET /api/v1/pokemons`

Lista todos los Pokémon. → [Guía completa](pokemon/listar.md)

### `POST /api/v1/pokemons`

Crea un Pokémon. → [Guía completa](pokemon/crear.md)

```json
{ "nombre": "Pikachu", "tipo": "Electrico", "foto": "https://ejemplo.com/pikachu.png", "precio": 35.5 }
```

Respuesta `201 Created` con cabecera `Location: http://localhost:8080/api/v1/pokemons/{id}`.

### `PUT /api/v1/pokemons/{id}`

Modifica un Pokémon. Mismo cuerpo que `POST`. → [Guía completa](pokemon/editar.md)

### `DELETE /api/v1/pokemons/{id}`

Elimina un Pokémon. Sin cuerpo en la petición ni en la respuesta. → [Guía completa](pokemon/eliminar.md)

### Modelos

**`PokemonRequest`** (entrada)

| Campo | Tipo | Obligatorio | Reglas |
|---|---|---|---|
| `nombre` | string | Sí | Sin espacios ni saltos de línea |
| `tipo` | string | Sí | — |
| `foto` | string | No | — |
| `precio` | number | — | Entre 0 y 100 |

**`PokemonResponse`** (salida)

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | integer | Identificador asignado por el repositorio |
| `nombre` | string | |
| `tipo` | string | |
| `foto` | string | URL de la imagen |
| `precio` | number | |
| `createdAt` | string (fecha ISO-8601) | Momento de creación |

## 5. Códigos de estado

| Código | Significado | Cuándo lo devuelve Pokémart |
|---|---|---|
| `200 OK` | Petición correcta con contenido | Listado (también si está vacío: `[]`) y modificación. |
| `201 Created` | Recurso creado | Creación, junto a la cabecera `Location`. |
| `204 No Content` | Correcto, sin contenido | Eliminación. |
| `400 Bad Request` | Petición incorrecta | Datos que no cumplen las validaciones o JSON mal formado. |
| `404 Not Found` | No existe | Id inexistente en `PUT`/`DELETE`, o una ruta que no existe. |
| `405 Method Not Allowed` | Método no soportado | Por ejemplo, `PATCH` sobre `/api/v1/pokemons/{id}`. |
| `500 Internal Server Error` | Error del servidor | Cualquier error no previsto. |

Todas las respuestas de error usan el formato `ProblemDetail` (ver [Gestión de errores](gestion-errores.md)).

## 6. Cómo probar la API

### Con curl

```bash
curl -i http://localhost:8080/api/v1/pokemons

curl -i -X POST http://localhost:8080/api/v1/pokemons \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Pikachu","tipo":"Electrico","foto":"","precio":35.5}'

curl -i -X PUT http://localhost:8080/api/v1/pokemons/1 \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Ivysaur","tipo":"Planta","foto":"","precio":45}'

curl -i -X DELETE http://localhost:8080/api/v1/pokemons/2
```

> En **Windows PowerShell**, `curl` es un alias de `Invoke-WebRequest`. Usar `curl.exe` y escapar las comillas del JSON, o utilizar Postman / Thunder Client.

### Con Postman o Thunder Client

1. Crear una petición con el método y la URL.
2. En `POST` y `PUT`: pestaña **Body → raw → JSON** y pegar el cuerpo.
3. Enviar y revisar el código de estado, las cabeceras y el cuerpo de la respuesta.

> 📷 **[IMAGEN PENDIENTE — `documentation/images/postman-coleccion.png`]**
> Captura de Postman o Thunder Client con las cuatro peticiones (GET, POST, PUT, DELETE) guardadas en una colección "Pokémart".

### Con un cliente Java

Ver [Cliente REST en Java](cliente-rest.md).
