package es.etg.daw.dawes.store.pokemon.infraestructure.web.rest.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
    name = "PokemonResponse",
    description = "Representación de un Pokémon devuelta por la API de la tienda"
)
public record PokemonResponse(

    @Schema(
        description = "Identificador único del Pokémon en el catálogo.",
        example = "1",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    int id,

    @Schema(
        description = "Nombre del Pokémon.",
        example = "Pikachu"
    )
    String nombre,

    @Schema(
        description = "Tipo elemental o de categoría del Pokémon en la tienda.",
        example = "Eléctrico"
    )
    String tipo,

    @Schema(
        description = "URL o ruta de la imagen asociada al Pokémon (puede ser nula).",
        example = "https://cdn.ejemplo.es/pokemons/pikachu.png",
        nullable = true
    )
    String foto,

    @Schema(
        description = "Precio unitario del Pokémon en la tienda, comprendido entre 0 y 100.",
        example = "29.99",
        minimum = "0",
        maximum = "100"
    )
    double precio,

    @Schema(
        description = "Fecha y hora de creación del Pokémon en el catálogo.",
        example = "2026-12-15T02:48:00",
        type = "string",
        format = "date-time",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    LocalDateTime createdAt
) {

}