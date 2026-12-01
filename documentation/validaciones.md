# Validaciones

[← Volver al README](../README.md)

Antes de crear o modificar un Pokémon, la aplicación comprueba que los datos recibidos son correctos. Para ello usamos **Bean Validation** (Jakarta Validation), incluido con `spring-boot-starter-validation`.

---

## Reglas de `PokemonRequest`

```java
public record PokemonRequest(

    @NotBlank(message = "{pokemon.valid.nombre.no_vacio}")
    @NombradoPokemon(message = "{pokemon.valid.nombre.nombrado_validation}")
    String nombre,

    @NotBlank(message = "{pokemon.valid.tipo.no_vacio}")
    String tipo,

    String foto,

    @Min(value = 0, message = "{pokemon.valid.precio.min}")
    @Max(value = 100, message = "{pokemon.valid.precio.max}")
    double precio) {
}
```

| Campo | Anotación | Regla |
|---|---|---|
| `nombre` | `@NotBlank` | No puede ser nulo, vacío ni solo espacios. |
| `nombre` | `@NombradoPokemon` *(propia)* | No puede contener espacios ni saltos de línea. |
| `tipo` | `@NotBlank` | No puede ser nulo, vacío ni solo espacios. |
| `foto` | — | Opcional. |
| `precio` | `@Min(0)` | No puede ser negativo. |
| `precio` | `@Max(100)` | No puede superar 100. |

## Activación con `@Valid`

Las anotaciones por sí solas no hacen nada: hay que pedir a Spring que valide el objeto con **`@Valid`** en el controlador. Se aplica en `POST` y `PUT`:

```java
@PostMapping
public ResponseEntity<PokemonResponse> createPokemon(@Valid @RequestBody PokemonRequest request) { ... }

@PutMapping("/{id}")
public ResponseEntity<PokemonResponse> editPokemon(@PathVariable int id,
                                                   @Valid @RequestBody PokemonRequest pokemonRequest) { ... }
```

Si alguna regla falla, Spring lanza `MethodArgumentNotValidException` **antes de ejecutar el método**, por lo que los datos incorrectos nunca llegan a los servicios ni al repositorio. La excepción se transforma en una respuesta `400 Bad Request` (ver [Gestión de errores](gestion-errores.md)).

```mermaid
flowchart LR
    A[Petición JSON] --> B{"@Valid<br/>¿datos correctos?"}
    B -- Sí --> C[Controller → Service → UseCase]
    B -- No --> D[MethodArgumentNotValidException]
    D --> E[400 Bad Request<br/>con la lista de errores]
```

## Validación personalizada: `@NombradoPokemon`

Bean Validation no trae ninguna anotación para "sin espacios", así que creamos la nuestra. Se compone de dos piezas:

### 1. La anotación

```java
@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = NombradoPokemonValidator.class)
@Documented
public @interface NombradoPokemon {
    String message() default "{es.etg.daw.dawes.store.pokemon.infraestructure.web.validation.NombradoPokemon}";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
```

| Elemento | Función |
|---|---|
| `@Target(FIELD)` | La anotación solo se puede poner sobre atributos. |
| `@Retention(RUNTIME)` | Tiene que existir en tiempo de ejecución para que el validador la lea. |
| `@Constraint(validatedBy = ...)` | Indica qué clase contiene la lógica de validación. |
| `message()` | Mensaje de error por defecto. |
| `groups()` | Permite aplicar la regla solo en ciertos casos (por ejemplo, solo al crear). |
| `payload()` | Metadatos adicionales sobre el error (uso avanzado). |

### 2. El validador

```java
public class NombradoPokemonValidator implements ConstraintValidator<NombradoPokemon, String> {

    public final static String STR_BLANCO = " ";
    public final static String STR_SALTO = "\n";

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if(value == null || value.length() == 0 || value.contains(STR_BLANCO) || value.contains(STR_SALTO))
            return false;
        return true;
    }
}
```

`ConstraintValidator<NombradoPokemon, String>` indica que valida la anotación `@NombradoPokemon` sobre campos de tipo `String`. El método `isValid` devuelve `false` si el nombre es nulo, está vacío o contiene un espacio o un salto de línea.

## Mensajes de error en `messages.properties`

Los mensajes no se escriben directamente en el código: se usan **claves entre llaves** (`{pokemon.valid.precio.max}`) cuyo texto está en `src/main/resources/messages.properties`. Así todos los textos están en un único fichero y sería fácil traducirlos a otros idiomas.

```properties
pokemon.valid.nombre.no_vacio = El nombre del pokemon no puede estar vacío
pokemon.valid.nombre.nombrado_validation = No se permiten blancos ni saltos de línea en el nombre del pokemon
pokemon.valid.tipo.no_vacio = El tipo del pokemon no puede estar vacío
pokemon.valid.precio.min = El precio del pokemon no puede ser inferior a 0
pokemon.valid.precio.max = El precio del pokemon no puede ser superior a 100
```

## Ejemplo

Petición con varios errores:

```bash
curl -i -X POST http://localhost:8080/api/v1/pokemons \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Mr Mime","tipo":"","precio":150}'
```

Errores detectados:

| Campo | Mensaje |
|---|---|
| `nombre` | No se permiten blancos ni saltos de línea en el nombre del pokemon |
| `tipo` | El tipo del pokemon no puede estar vacío |
| `precio` | El precio del pokemon no puede ser superior a 100 |

> 📷 **[IMAGEN PENDIENTE — `documentation/images/validacion-error.png`]**
> Captura de la respuesta `400 Bad Request` a la petición anterior, mostrando los mensajes de error de cada campo.

## Limitación conocida

`precio` es de tipo `double` (primitivo), por lo que no puede ser `null` y no se le puede aplicar `@NotNull`. Si el cliente no envía el campo, el resultado depende de la configuración de Jackson (asignar `0` o rechazar el JSON), pero en ningún caso se muestra un mensaje de validación claro. Para controlarlo con Bean Validation habría que cambiarlo a `Double` y añadir `@NotNull`.
