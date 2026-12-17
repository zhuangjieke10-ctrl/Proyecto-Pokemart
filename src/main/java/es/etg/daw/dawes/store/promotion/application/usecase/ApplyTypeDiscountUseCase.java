package es.etg.daw.dawes.store.promotion.application.usecase;

import es.etg.daw.dawes.store.pokemon.infraestructure.web.rest.dto.PokemonRequest;
import es.etg.daw.dawes.store.pokemon.infraestructure.web.rest.dto.PokemonResponse;
import es.etg.daw.dawes.store.promotion.application.command.ApplyTypeDiscountCommand;
import es.etg.daw.dawes.store.promotion.domain.error.PokemonUpdateException;
import es.etg.daw.dawes.store.promotion.domain.model.DiscountPolicy;
import es.etg.daw.dawes.store.promotion.domain.repository.PokemonCatalogRepository;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class ApplyTypeDiscountUseCase {

    private PokemonCatalogRepository pokemonCatalogRepository;

    public List<PokemonResponse> apply(
            ApplyTypeDiscountCommand comando, List<Integer> fallidos) {

        List<PokemonResponse> resultado = new ArrayList<>();

        DiscountPolicy policy = DiscountPolicy.builder()
                .discountPercentage(comando.descuento())
                .build();

        List<PokemonResponse> pokemonsTipo =
                pokemonCatalogRepository.getAll().stream()
                .filter(p -> p.tipo() != null
                        && p.tipo().equalsIgnoreCase(comando.tipo()))
                .toList();

        for (PokemonResponse p : pokemonsTipo) {

            double nuevoPrecio = policy.applyTo(p.precio());

            PokemonRequest updatedRequest = new PokemonRequest(
                    p.nombre(),
                    p.tipo(),
                    p.foto(),
                    nuevoPrecio
            );

            try {
                resultado.add(
                        pokemonCatalogRepository.update(
                                p.id(), updatedRequest)
                );
            } catch (PokemonUpdateException ex) {
                fallidos.add(p.id());
            }
        }

        return resultado;
    }
}
