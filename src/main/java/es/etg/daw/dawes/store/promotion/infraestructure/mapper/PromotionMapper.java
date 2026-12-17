package es.etg.daw.dawes.store.promotion.infraestructure.mapper;

import es.etg.daw.dawes.store.promotion.application.command.ApplyTypeDiscountCommand;
import es.etg.daw.dawes.store.promotion.infraestructure.web.rest.dto.PromotionResponse;
import es.etg.daw.dawes.store.promotion.infraestructure.web.rest.dto.TypeDiscountRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PromotionMapper {

    ApplyTypeDiscountCommand toCommand(TypeDiscountRequest request);

    PromotionResponse toResponse(ApplyTypeDiscountCommand comando, int pokemonAfectados);
}