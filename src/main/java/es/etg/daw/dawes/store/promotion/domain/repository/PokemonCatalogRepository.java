package es.etg.daw.dawes.store.promotion.domain.repository;

import es.etg.daw.dawes.store.pokemon.infraestructure.web.rest.dto.PokemonRequest;
import es.etg.daw.dawes.store.pokemon.infraestructure.web.rest.dto.PokemonResponse;
import java.util.List;

public interface PokemonCatalogRepository {

    List<PokemonResponse> getAll();

    PokemonResponse create(PokemonRequest request);

    PokemonResponse update(int id, PokemonRequest request);

    void deleteById(int id);
}

