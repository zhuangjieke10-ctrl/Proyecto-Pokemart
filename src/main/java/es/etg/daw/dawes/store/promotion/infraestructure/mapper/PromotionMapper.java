package es.etg.daw.dawes.store.promotion.infraestructure.mapper;

import es.etg.daw.dawes.store.promotion.application.command.ApplyTypeDiscountCommand;
import es.etg.daw.dawes.store.promotion.infraestructure.web.rest.dto.PromotionResponse;
import es.etg.daw.dawes.store.promotion.infraestructure.web.rest.dto.TypeDiscountRequest;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PromotionMapper {

    ApplyTypeDiscountCommand toCommand(TypeDiscountRequest request);

    @Mapping(source = "request.tipo", target = "tipo")
    @Mapping(source = "request.descuento", target = "descuento")
    @Mapping(source = "pokemonAfectados", target = "pokemonAfectados")
    @Mapping(source = "pokemonFallidos", target = "pokemonFallidos")
    @Mapping(source = "actualizados", target = "actualizados")
    @Mapping(source = "fallidos", target = "fallidos")
    PromotionResponse toResponse(TypeDiscountRequest request,
                                 int pokemonAfectados,
                                 int pokemonFallidos,
                                 List<Integer> actualizados,
                                 List<Integer> fallidos);
}
