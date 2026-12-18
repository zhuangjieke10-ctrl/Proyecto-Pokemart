package es.etg.daw.dawes.store.promotion.application.result;

import java.util.List;

import es.etg.daw.dawes.store.pokemon.infraestructure.web.rest.dto.PokemonResponse;

public record PromotionResult(
    List<PokemonResponse> actualizados,
    List<PokemonResponse> fallidos
) {}