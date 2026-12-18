package es.etg.daw.dawes.store.promotion.infraestructure.client;

import es.etg.daw.dawes.store.pokemon.domain.error.EntityNotFoundException.PokemonNotFoundException;
import es.etg.daw.dawes.store.pokemon.infraestructure.web.rest.dto.PokemonRequest;
import es.etg.daw.dawes.store.pokemon.infraestructure.web.rest.dto.PokemonResponse;
import es.etg.daw.dawes.store.promotion.domain.repository.PokemonCatalogRepository;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Repository
public class RestClientPokemonCatalogRepository implements PokemonCatalogRepository {

    private static final String POKEMONS_PATH = "/api/v1/pokemons";
    private static final ParameterizedTypeReference<List<PokemonResponse>> POKEMON_LIST_TYPE =
            new ParameterizedTypeReference<>() {};

    private final RestClient restClient;

    public RestClientPokemonCatalogRepository(
            @Qualifier("pokemonRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public List<PokemonResponse> getAll() {
        List<PokemonResponse> pokemons = restClient.get()
                .uri(POKEMONS_PATH)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw new IllegalStateException(
                            "Error al consultar Pokémon (" + response.getStatusCode() + "): "
                                    + readBody(response.getBody().readAllBytes()));
                })
                .body(POKEMON_LIST_TYPE);

        return pokemons != null ? pokemons : List.of();
    }

    @Override
    public PokemonResponse create(PokemonRequest request) {
        return restClient.post()
                .uri(POKEMONS_PATH)
                .body(request)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (req, response) -> {
                    throw new IllegalArgumentException(
                            "Solicitud inválida al crear Pokémon: "
                                    + readBody(response.getBody().readAllBytes()));
                })
                .onStatus(HttpStatusCode::is5xxServerError, (req, response) -> {
                    throw new IllegalStateException(
                            "Fallo del servidor al crear Pokémon: "
                                    + readBody(response.getBody().readAllBytes()));
                })
                .body(PokemonResponse.class);
    }

    @Override
    public PokemonResponse update(int id, PokemonRequest request) {
        return restClient.put()
                .uri(POKEMONS_PATH + "/{id}", id)
                .body(request)
                .retrieve()
                .onStatus(status -> status.value() == 404, (req, response) -> {
                    throw new PokemonNotFoundException(id);
                })
                .onStatus(status -> status.value() == 400, (req, response) -> {
                    throw new IllegalArgumentException(
                        "Datos inválidos al intentar actualizar un Pokémon con el id: " + id
                    );
                })
                .onStatus(HttpStatusCode::isError, (req, response) -> {
                    throw new IllegalStateException(
                            "Error al actualizar Pokémon id=" + id + ": "
                                    + readBody(response.getBody().readAllBytes()));
                })
                .body(PokemonResponse.class);
    }

    @Override
    public void deleteById(int id) {
        restClient.delete()
                .uri(POKEMONS_PATH + "/{id}", id)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (req, response) -> {
                    throw new IllegalStateException(
                            "Error al borrar Pokémon id=" + id + ": "
                                    + readBody(response.getBody().readAllBytes()));
                })
                .toBodilessEntity();
    }

    private String readBody(byte[] bytes) {
        try {
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (Exception ex) {
            return "";
        }
    }
}