package es.etg.daw.dawes.store.promotion.infraestructure.client;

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
    private static final String POKEMON_BY_ID_PATH = POKEMONS_PATH + "/{id}";
    private static final String POKEMON_CLIENT_QUALIFIER = "pokemonRestClient";

    private static final String MSG_ERROR_GET_ALL = "Error al consultar Pokémon (%s): %s";
    private static final String MSG_ERROR_CREATE_BAD_REQUEST = "Solicitud inválida al crear Pokémon: %s";
    private static final String MSG_ERROR_CREATE_SERVER = "Fallo del servidor al crear Pokémon: %s";
    private static final String MSG_ERROR_UPDATE_NOT_FOUND = "Pokémon no encontrado con id=%d";
    private static final String MSG_ERROR_UPDATE = "Error al actualizar Pokémon id=%d: %s";
    private static final String MSG_ERROR_DELETE = "Error al borrar Pokémon id=%d: %s";

    private static final int HTTP_NOT_FOUND = 404;
    private static final String EMPTY_BODY = "";

    private static final ParameterizedTypeReference<List<PokemonResponse>> POKEMON_LIST_TYPE =
            new ParameterizedTypeReference<>() {};

    private final RestClient restClient;

    public RestClientPokemonCatalogRepository(
            @Qualifier(POKEMON_CLIENT_QUALIFIER) RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public List<PokemonResponse> getAll() {
        List<PokemonResponse> pokemons = restClient.get()
                .uri(POKEMONS_PATH)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw new IllegalStateException(
                            String.format(MSG_ERROR_GET_ALL,
                                    response.getStatusCode(),
                                    readBody(response.getBody().readAllBytes())));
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
                            String.format(MSG_ERROR_CREATE_BAD_REQUEST,
                                    readBody(response.getBody().readAllBytes())));
                })
                .onStatus(HttpStatusCode::is5xxServerError, (req, response) -> {
                    throw new IllegalStateException(
                            String.format(MSG_ERROR_CREATE_SERVER,
                                    readBody(response.getBody().readAllBytes())));
                })
                .body(PokemonResponse.class);
    }

    @Override
    public PokemonResponse update(int id, PokemonRequest request) {
        return restClient.put()
                .uri(POKEMON_BY_ID_PATH, id)
                .body(request)
                .retrieve()
                .onStatus(status -> status.value() == HTTP_NOT_FOUND, (req, response) -> {
                    byte[] bodyBytes = response.getBody().readAllBytes();
                    throw HttpClientErrorException.create(
                            response.getStatusCode(),
                            String.format(MSG_ERROR_UPDATE_NOT_FOUND, id),
                            response.getHeaders(),
                            bodyBytes,
                            StandardCharsets.UTF_8);
                })
                .onStatus(HttpStatusCode::isError, (req, response) -> {
                    throw new IllegalStateException(
                            String.format(MSG_ERROR_UPDATE, id,
                                    readBody(response.getBody().readAllBytes())));
                })
                .body(PokemonResponse.class);
    }

    @Override
    public void deleteById(int id) {
        restClient.delete()
                .uri(POKEMON_BY_ID_PATH, id)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (req, response) -> {
                    throw new IllegalStateException(
                            String.format(MSG_ERROR_DELETE, id,
                                    readBody(response.getBody().readAllBytes())));
                })
                .toBodilessEntity();
    }

    private String readBody(byte[] bytes) {
        try {
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (Exception ex) {
            return EMPTY_BODY;
        }
    }
}