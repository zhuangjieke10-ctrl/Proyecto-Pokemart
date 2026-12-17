package es.etg.daw.dawes.store.promotion.application.command;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.Accessors;

@Getter
@AllArgsConstructor
@Accessors(fluent = true)
public class ApplyTypeDiscountCommand {

    private String tipo;
    private double descuento;
}