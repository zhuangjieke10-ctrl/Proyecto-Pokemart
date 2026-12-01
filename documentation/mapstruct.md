# MapStruct

[← Volver al README](../README.md)

**MapStruct** es una librería que **genera automáticamente, al compilar, el código que copia datos de un objeto a otro**. En Pokémart la usamos para convertir entre los DTO web, los comandos y el modelo.

---

## ¿Qué conversiones necesitamos?

```mermaid
flowchart LR
    Req[PokemonRequest<br/>DTO de entrada] -->|toCommand| CC[CreatePokemonCommand]
    Req -->|"toCommand(id, request)"| EC[EditPokemonCommand]
    P[Pokemon<br/>modelo] -->|toResponse| Res[PokemonResponse<br/>DTO de salida]
```

Estas conversiones existen porque cada capa tiene sus propios objetos (ver [Arquitectura](arquitectura.md#patrón-command)): la web no debe exponer el modelo y la aplicación no debe depender de los DTO.

## Antes: mapper manual

La primera versión era una clase con métodos estáticos que copiaba los campos uno a uno:

```java
public class PokemonMapper {

    public static CreatePokemonCommand toCommand(PokemonRequest request){
        return new CreatePokemonCommand(request.nombre(),
                                    request.tipo(), request.foto(),
                                    request.precio());
    }

    public static PokemonResponse toResponse(Pokemon pokemon){
        return new PokemonResponse(pokemon.getId(), pokemon.getNombre(),
                                pokemon.getTipo(), pokemon.getFoto(),
                                pokemon.getPrecio(), pokemon.getCreatedAt());
    }
    // ...
}
```

**Problemas:** mucho código repetitivo, fácil equivocarse con el orden de los parámetros y hay que actualizarlo a mano cada vez que se añade un campo.

## Después: mapper con MapStruct

Ahora solo se **declara una interfaz** y MapStruct escribe la implementación:

```java
@Mapper(componentModel = "spring")
public interface PokemonMapper {

    CreatePokemonCommand toCommand(PokemonRequest request);

    PokemonResponse toResponse(Pokemon pokemon);

    @Mapping(source = "id", target = "id")
    EditPokemonCommand toCommand(int id, PokemonRequest request);
}
```

| Elemento | Significado |
|---|---|
| `@Mapper` | Indica a MapStruct que debe generar una implementación de esta interfaz. |
| `componentModel = "spring"` | La implementación generada se registra como *bean* de Spring, así que se **inyecta** en el controlador en lugar de usar métodos estáticos. |
| `@Mapping(source = "id", target = "id")` | En `toCommand(int id, PokemonRequest request)` hay dos orígenes de datos. Esta anotación indica que el `id` del comando sale del parámetro `id`; el resto de campos (`nombre`, `tipo`, `foto`, `precio`) se toman del `request` por coincidencia de nombre. |

MapStruct empareja los campos **por nombre**. Por eso es importante que `PokemonRequest`, los comandos, `Pokemon` y `PokemonResponse` usen los mismos nombres de atributos.

### Uso en el controlador

```java
private final PokemonMapper pokemonMapper; // inyectado por Spring

CreatePokemonCommand comando = pokemonMapper.toCommand(request);
PokemonResponse response = pokemonMapper.toResponse(pokemon);
```

### Código generado

Al compilar, MapStruct crea la clase `PokemonMapperImpl` en `target/generated-sources/annotations/`. Se puede abrir para ver que hace lo mismo que el *mapper* manual.

> 📷 **[IMAGEN PENDIENTE — `documentation/images/mapstruct-generado.png`]**
> Captura del IDE mostrando la clase generada `PokemonMapperImpl.java` dentro de `target/generated-sources/annotations/es/etg/daw/dawes/store/pokemon/infraestructure/mapper/`.

## Configuración en Maven

Se necesitan la librería, su procesador de anotaciones y, como también usamos Lombok, el **binding** entre ambos:

```xml
<properties>
    <org.mapstruct.version>1.6.3</org.mapstruct.version>
    <org.lombok.version>1.18.32</org.lombok.version>
    <lombok-mapstruct-binding.version>0.2.0</lombok-mapstruct-binding.version>
</properties>
```

```xml
<annotationProcessorPaths>
    <path>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <version>${org.lombok.version}</version>
    </path>
    <path>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok-mapstruct-binding</artifactId>
        <version>${lombok-mapstruct-binding.version}</version>
    </path>
    <path>
        <groupId>org.mapstruct</groupId>
        <artifactId>mapstruct-processor</artifactId>
        <version>${org.mapstruct.version}</version>
    </path>
</annotationProcessorPaths>
```

> **¿Por qué el binding?** Lombok y MapStruct trabajan durante la compilación. MapStruct necesita los *getters* y constructores que genera Lombok, así que Lombok tiene que ejecutarse primero. `lombok-mapstruct-binding` garantiza ese orden.

## Ventajas obtenidas

- Menos código y menos errores al copiar campos.
- El *mapper* se inyecta como cualquier otro *bean*.
- Si se añade un campo con el mismo nombre en origen y destino, se mapea solo.
- El cambio afectó **solo a la clase del mapper** y a cómo se usaba en el controlador; el resto de capas no se tocó.
