package es.etg.daw.dawes.store.promotion.infraestructure.web.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
        name = "PromotionResponse",
        description = "Resumen de la campaña de descuento aplicada"
)
public record PromotionResponse(
        @Schema(description = "Tipo elemental rebajado", example = "Eléctrico")
        String tipo,

        @Schema(description = "Porcentaje de descuento aplicado", example = "15.0")
        double descuento,

        @Schema(description = "Número de Pokémon cuyo precio se ha actualizado", example = "7")
        int pokemonAfectados
) {}