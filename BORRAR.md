# Ampliación: gestión de errores en promociones

## Objetivo

Permitir que una promoción por tipo continúe aunque la actualización de un Pokémon devuelva un error HTTP 400 o 404. La respuesta debe distinguir los Pokémon actualizados de los fallidos.

## 1. Repositorio de infraestructura

En `RestClientPokemonCatalogRepository.update()`, se añaden manejadores específicos antes del manejador genérico de errores:

```java
.onStatus(status -> status.value() == 404, (req, response) -> {
    throw new PokemonNotFoundException(id);
})
.onStatus(status -> status.value() == 400, (req, response) -> {
    throw new IllegalArgumentException(
        "Datos inválidos al actualizar Pokémon con id=" + id
    );
})
```

El resto del método permanece igual. Los demás errores HTTP siguen lanzando `IllegalStateException`. Se reutiliza la excepción personalizada existente para el 404 y una excepción estándar de Java para el 400.

## 2. Resultado de aplicación

Se crea `PromotionResult.java` en `promotion/application/result`:

```java
public record PromotionResult(
    List<PokemonResponse> actualizados,
    List<PokemonResponse> fallidos
) {}
```

Este objeto permite devolver ambas listas sin perder la distinción entre éxito y fallo.

## 3. UseCase

En `ApplyTypeDiscountUseCase`, se cambia el tipo de retorno de `apply()` a `PromotionResult` y se añade una segunda lista:

```java
List<PokemonResponse> resultado = new ArrayList<>();
List<PokemonResponse> pokemonFallidos = new ArrayList<>();
```

Dentro del bucle, después de calcular el precio y construir `updatedRequest`, se controla cada actualización individualmente:

```java
try {
    resultado.add(pokemonCatalogRepository.update(p.id(), updatedRequest));
} catch (PokemonNotFoundException | IllegalArgumentException e) {
    pokemonFallidos.add(p);
}
```

Al finalizar el bucle:

```java
return new PromotionResult(resultado, pokemonFallidos);
```

El multi-catch permite registrar ambos tipos de error sin interrumpir las siguientes iteraciones. Los fallidos contienen los datos originales del Pokémon, no el motivo del error.

## 4. Service

Se cambia el tipo de retorno de `applyDiscount()` de `List<PokemonResponse>` a `PromotionResult`. El servicio continúa delegando en el UseCase, sin añadir lógica de negocio.

## 5. DTO de respuesta

Se crea `PromotionResponse.java` en el paquete de DTO de infraestructura:

```java
public record PromotionResponse(
    List<PokemonResponse> actualizados,
    List<PokemonResponse> fallidos
) {}
```

Se separa así el resultado de aplicación del formato de respuesta HTTP.

## 6. Mapper

Se conserva `toCommand()` y se añade a `PromotionMapper`:

```java
public PromotionResponse toResponse(PromotionResult result) {
    return new PromotionResponse(result.actualizados(), result.fallidos());
}
```

## 7. Controller

Se adapta el endpoint para recibir el nuevo resultado y convertirlo al DTO de respuesta:

```java
@PostMapping("/type-discount")
public ResponseEntity<PromotionResponse> applyTypeDiscount(
        @Valid @RequestBody TypeDiscountRequest request) {
    ApplyTypeDiscountCommand comando = promotionMapper.toCommand(request);
    PromotionResult resultado = applyTypeDiscountService.applyDiscount(comando);
    return ResponseEntity.ok(promotionMapper.toResponse(resultado));
}
```

## 8. Flujo completo

```mermaid
flowchart TD
    A[TypeDiscountRequest] --> B[Mapper: toCommand]
    B --> C[Service]
    C --> D[UseCase]
    D --> E[Repositorio: update]
    E --> F{Resultado HTTP}
    F -->|Éxito| G[Lista de actualizados]
    F -->|400 o 404| H[Lista de fallidos]
    G --> I[PromotionResult]
    H --> I
    I --> J[Service y Controller]
    J --> K[Mapper: toResponse]
    K --> L[PromotionResponse]
```

## 9. Pruebas

Arrancar la aplicación y consultar los Pokémon disponibles:

```bash
./mvnw spring-boot:run
```

En otra terminal:

```bash
curl -s http://localhost:8080/api/v1/pokemons | jq
curl -s -X POST http://localhost:8080/api/v1/promotions/type-discount \
  -H 'Content-Type: application/json' \
  -d '{"tipo":"type1","descuento":15}' | jq
```

Adaptar el tipo y el puerto a los datos del proyecto. `jq` es opcional.

Para simular un fallo, añadir temporalmente al inicio de `update()` una excepción para un identificador existente del tipo seleccionado:

```java
if (id == 2) {
    throw new PokemonNotFoundException(id);
}
```

Repetir la prueba con `IllegalArgumentException` para simular el 400. Eliminar el código temporal después de las pruebas.

Ejemplo ilustrativo de respuesta (campos abreviados):

```json
{
  "actualizados": [{"id": 1}, {"id": 3}],
  "fallidos": [{"id": 2}]
}
```

- [ ] Los Pokémon correctos aparecen en `actualizados`.
- [ ] Los errores 400 y 404 aparecen en `fallidos`.
- [ ] Las actualizaciones posteriores al fallo se ejecutan.
- [ ] Se elimina el código temporal de simulación.

La simulación directa comprueba el UseCase, pero no los manejadores HTTP. Para comprobarlos también, se puede utilizar WireMock con respuestas reales simuladas de 400 y 404. Cada petición exitosa vuelve a descontar el precio actual; conviene restablecer los datos entre pruebas.

## Consideraciones

Los fragmentos documentan los cambios acordados durante la práctica; no se ha compilado ni ejecutado el proyecto completo. Se presupone que el constructor de `PokemonNotFoundException` acepta el ID y que se añaden los imports necesarios. Se mantiene el uso de `PokemonResponse` en aplicación para respetar la estructura existente, aunque en una Clean Architecture más estricta se evitaría depender de DTO de infraestructura desde aplicación.
