package es.etg.daw.dawes.store.promotion.infraestructure.mapper;

import es.etg.daw.dawes.store.promotion.application.command.ApplyTypeDiscountCommand;
import es.etg.daw.dawes.store.promotion.application.result.PromotionResult;
import es.etg.daw.dawes.store.promotion.infraestructure.web.rest.dto.PromotionResponse;
import es.etg.daw.dawes.store.promotion.infraestructure.web.rest.dto.TypeDiscountRequest;
import org.springframework.stereotype.Component;

@Component
public class PromotionMapper {

    public ApplyTypeDiscountCommand toCommand(TypeDiscountRequest request) {
        return new ApplyTypeDiscountCommand(
                request.tipo(),
                request.descuento()
        );
    }

    public PromotionResponse toResponse(PromotionResult result) {
        return new PromotionResponse(
            result.actualizados(),
            result.fallidos()
        );
    }
}