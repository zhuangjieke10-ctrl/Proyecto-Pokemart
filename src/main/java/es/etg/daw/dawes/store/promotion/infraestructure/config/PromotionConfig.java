package es.etg.daw.dawes.store.promotion.infraestructure.config;

import es.etg.daw.dawes.store.promotion.application.usecase.ApplyTypeDiscountUseCase;
import es.etg.daw.dawes.store.promotion.domain.repository.PokemonCatalogRepository;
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

    @Bean("pokemonRestClient")
    public RestClient pokemonRestClient(
            RestClient.Builder builder,
            //este valor lo leemos del application.propertes, si no existe, se usa el valor por defecto
            @Value("${store.pokemon-api.base-url:http://localhost:8080}") String baseUrl) {

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(3));
        requestFactory.setReadTimeout(Duration.ofSeconds(5));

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
