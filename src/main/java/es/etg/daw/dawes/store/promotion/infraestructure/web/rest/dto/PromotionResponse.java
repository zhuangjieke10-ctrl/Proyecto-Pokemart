package es.etg.daw.dawes.store.promotion.infraestructure.web.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(
        name = "PromotionResponse",
        description = "Resumen de la campaña de descuento por tipo"
)
public record PromotionResponse(
        String tipo,
        double descuento,
        int pokemonAfectados,
        int pokemonFallidos,
        List<Integer> actualizados,
        List<Integer> fallidos
) {}
