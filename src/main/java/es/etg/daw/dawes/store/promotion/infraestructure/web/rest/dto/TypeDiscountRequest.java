package es.etg.daw.dawes.store.promotion.infraestructure.web.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Schema(
        name = "TypeDiscountRequest",
        description = "Datos necesarios para aplicar una campaña de descuento por tipo elemental de Pokémon"
)
public record TypeDiscountRequest(
        @Schema(
                description = "Tipo elemental de los Pokémon a rebajar.",
                example = "Eléctrico",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank(message = "El tipo de Pokémon no puede estar vacío")
        String tipo,

        @Schema(
                description = "Porcentaje de descuento a aplicar, comprendido entre 0 y 90.",
                example = "15.0",
                minimum = "0",
                maximum = "90",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @Min(value = 0, message = "El descuento mínimo es 0%")
        @Max(value = 90, message = "El descuento máximo es 90%")
        double descuento
) {}
