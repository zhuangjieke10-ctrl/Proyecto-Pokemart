# Cliente REST en Java

[← Volver al README](../README.md)

Una API REST no depende del navegador: cualquier programa que sepa hacer peticiones HTTP puede usarla. En esta práctica consumimos servicios REST desde **Java** con la clase `HttpClient` del JDK y **Jackson** para trabajar con JSON.

> ✏️ **[COMPLETAR]** Indicar aquí dónde está el código del cliente (repositorio, carpeta o enlace) y, si se probó primero contra JSONPlaceholder, explicarlo brevemente.

---

## Piezas del cliente

| Pieza | Función |
|---|---|
| `HttpClient` | Objeto que envía las peticiones. Se crea una vez y se reutiliza. |
| `HttpRequest` | Describe una petición: URL, método, cabeceras y cuerpo. |
| `HttpResponse<String>` | Respuesta del servidor: código de estado, cabeceras y cuerpo como texto. |
| `ObjectMapper` (Jackson) | Convierte el texto JSON en objetos Java y viceversa. |

```mermaid
sequenceDiagram
    participant App as Cliente Java
    participant OM as ObjectMapper
    participant HC as HttpClient
    participant API as Pokémart API

    App->>OM: writeValueAsString(request)
    OM-->>App: JSON
    App->>HC: send(HttpRequest POST)
    HC->>API: POST /api/v1/pokemons
    API-->>HC: 201 + JSON
    HC-->>App: HttpResponse<String>
    App->>OM: readValue(body, Pokemon.class)
    OM-->>App: objeto Java
```

## Dependencias (Maven)

```xml
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
    <version>[COMPLETAR versión usada]</version>
</dependency>
<!-- Necesario para leer el campo createdAt (LocalDateTime) -->
<dependency>
    <groupId>com.fasterxml.jackson.datatype</groupId>
    <artifactId>jackson-datatype-jsr310</artifactId>
    <version>[COMPLETAR versión usada]</version>
</dependency>
```

`HttpClient` forma parte del JDK desde Java 11, así que no necesita dependencia.

## Ejemplo contra la API de Pokémart

Modelos del cliente (mismos nombres de campo que el JSON de la API):

```java
public record PokemonRequest(String nombre, String tipo, String foto, double precio) {}

public record Pokemon(int id, String nombre, String tipo, String foto,
                      double precio, LocalDateTime createdAt) {}
```

Cliente con las cuatro operaciones:

```java
public class PokemartClient {

    private static final String URL_BASE = "http://localhost:8080/api/v1/pokemons";
    private static final String JSON = "application/json";

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());

    // GET: listar todos los pokemon
    public List<Pokemon> listar() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(URL_BASE)).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        comprobarEstado(response, 200);
        return mapper.readValue(response.body(), new TypeReference<List<Pokemon>>(){});
    }

    // POST: crear un pokemon nuevo
    public Pokemon crear(PokemonRequest datos) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(URL_BASE))
                .header("Content-Type", JSON)
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(datos)))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        comprobarEstado(response, 201);
        return mapper.readValue(response.body(), Pokemon.class);
    }

    // PUT: modificar un pokemon existente
    public Pokemon modificar(int id, PokemonRequest datos) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(URL_BASE + "/" + id))
                .header("Content-Type", JSON)
                .PUT(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(datos)))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        comprobarEstado(response, 200);
        return mapper.readValue(response.body(), Pokemon.class);
    }

    // DELETE: eliminar un pokemon
    public void eliminar(int id) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(URL_BASE + "/" + id)).DELETE().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.discarding());
        comprobarEstado(response, 204);
    }

    private void comprobarEstado(HttpResponse<?> response, int esperado) {
        if(response.statusCode() != esperado){
            throw new IllegalStateException("Respuesta inesperada: " + response.statusCode() + " " + response.body());
        }
    }
}
```

Uso:

```java
PokemartClient cliente = new PokemartClient();

Pokemon nuevo = cliente.crear(new PokemonRequest("Pikachu", "Electrico", "", 35.5));
System.out.println("Creado con id " + nuevo.id());

for(Pokemon p : cliente.listar()){
    System.out.println(p.id() + " - " + p.nombre() + " (" + p.tipo() + ")");
}
```

> 📷 **[IMAGEN PENDIENTE — `documentation/images/cliente-rest-consola.png`]**
> Captura de la consola del IDE ejecutando el cliente Java contra Pokémart (con la aplicación arrancada), mostrando el Pokémon creado y el listado.

## Puntos clave

- **Cabecera `Content-Type: application/json`** en `POST` y `PUT`: sin ella el servidor no interpreta el cuerpo como JSON.
- **Comprobar el código de estado** antes de leer el cuerpo: si hay un error, el cuerpo no es un Pokémon sino un `ProblemDetail` (ver [Gestión de errores](gestion-errores.md)).
- **`TypeReference<List<Pokemon>>`** es necesario para listas: por el borrado de tipos de Java, `List.class` no le dice a Jackson qué hay dentro de la lista.
- **`JavaTimeModule`** permite a Jackson leer fechas como `LocalDateTime`.
- `client.send(...)` es **síncrono** (espera la respuesta). `HttpClient` también ofrece `sendAsync(...)`, que devuelve un `CompletableFuture`; es útil en interfaces gráficas para no bloquear la ventana mientras llega la respuesta.
