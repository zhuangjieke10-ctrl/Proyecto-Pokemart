package es.etg.daw.dawes.store.pokemon.infraestructure.web.rest.dto;

import es.etg.daw.dawes.store.pokemon.infraestructure.web.validation.NombradoPokemon;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Schema(
    name = "PokemonRequest",
    description = "Datos necesarios para crear o actualizar un Pokémon en el catálogo de la tienda"
)
public record PokemonRequest(

    @Schema(
        description = "Nombre del Pokémon. Debe cumplir la regla de nombrado válida y no quedar en blanco.",
        example = "Pikachu",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank (message = "{pokemon.valid.nombre.no_vacio}")
    @NombradoPokemon (message = "{pokemon.valid.nombre.nombrado_validation}")
    String nombre,

    @Schema(
            description = "Tipo elemental o de categoría del Pokémon en la tienda.",
            example = "Eléctrico",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank (message = "{pokemon.valid.tipo.no_vacio}")
    String tipo,

    @Schema(
        description = "URL o ruta de la imagen asociada al Pokémon (opcional).",
        example = "https://cdn.ejemplo.es/pokemons/pikachu.png",
        nullable = true,
        requiredMode = Schema.RequiredMode.NOT_REQUIRED
    )
    String foto,


    @Schema(
        description = "Precio unitario del Pokémon en la tienda, comprendido entre 0 y 100.",
        example = "29.99",
        minimum = "0",
        maximum = "100",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @Min(value=0, message = "{pokemon.valid.precio.min}")
    @Max(value = 100, message = "{pokemon.valid.precio.max}")
    double precio) { 

}
