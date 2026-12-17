package es.etg.daw.dawes.store.promotion.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class DiscountPolicy {

    private static final String MSG_ERROR_PORCENTAJE = "El descuento debe estar entre 0% y 90%";
    private double discountPercentage;

    public double applyTo(double currentPrice) {
        if (discountPercentage < 0 || discountPercentage > 90) {
            throw new IllegalArgumentException(MSG_ERROR_PORCENTAJE);
        }
        double factor = 1.0 - (discountPercentage / 100.0);
        double nuevoPrecio = currentPrice * factor;
        return BigDecimal.valueOf(nuevoPrecio)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
