package es.etg.daw.dawes.store.promotion.infraestructure.web.rest.dto;

import java.util.List;

import es.etg.daw.dawes.store.pokemon.infraestructure.web.rest.dto.PokemonResponse;

public record PromotionResponse(
    List<PokemonResponse> actualizados,
    List<PokemonResponse> fallidos
) {}