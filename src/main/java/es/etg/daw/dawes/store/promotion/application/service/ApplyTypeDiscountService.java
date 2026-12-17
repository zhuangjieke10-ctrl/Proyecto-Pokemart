package es.etg.daw.dawes.store.promotion.application.service;

import es.etg.daw.dawes.store.pokemon.infraestructure.web.rest.dto.PokemonResponse;
import es.etg.daw.dawes.store.promotion.application.command.ApplyTypeDiscountCommand;
import es.etg.daw.dawes.store.promotion.application.usecase.ApplyTypeDiscountUseCase;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class ApplyTypeDiscountService {

    private final ApplyTypeDiscountUseCase applyTypeDiscountUseCase;

    public List<PokemonResponse> applyDiscount(
            ApplyTypeDiscountCommand comando, List<Integer> fallidos) {

        return applyTypeDiscountUseCase.apply(comando, fallidos);
    }
}
