package es.etg.daw.dawes.store.promotion.infraestructure.config;

import es.etg.daw.dawes.store.promotion.application.usecase.ApplyTypeDiscountUseCase;
import es.etg.daw.dawes.store.promotion.domain.repository.PokemonCatalogRepository;
import es.etg.daw.dawes.store.promotion.infraestructure.web.rest.dto.PromotionResponse;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class PromotionConfig {

    public static final String POKEMON_REST_CLIENT = "pokemonRestClient";

    private static final String BASE_URL_PROPERTY = "store.pokemon-api.base-url";
    private static final String DEFAULT_BASE_URL = "http://localhost:8080";
    private static final String BASE_URL_EXPRESSION =
            "${" + BASE_URL_PROPERTY + ":" + DEFAULT_BASE_URL + "}";

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(3);
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(5);

    @Bean(POKEMON_REST_CLIENT)
    public RestClient pokemonRestClient(
            RestClient.Builder builder,
            // este valor lo leemos del application.properties, si no existe, se usa el valor por defecto
            @Value(BASE_URL_EXPRESSION) String baseUrl) {

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(CONNECT_TIMEOUT);
        requestFactory.setReadTimeout(READ_TIMEOUT);

        return builder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Bean
    public ApplyTypeDiscountUseCase applyTypeDiscountUseCase(
            PokemonCatalogRepository pokemonCatalogRepository) {
        return new ApplyTypeDiscountUseCase(pokemonCatalogRepository);
    }

    @Bean
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }
}