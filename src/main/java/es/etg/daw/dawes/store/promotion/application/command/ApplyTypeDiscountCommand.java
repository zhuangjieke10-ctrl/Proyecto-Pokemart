package es.etg.daw.dawes.store.promotion.application.command;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.Accessors;

// Esta clase tiene los datos necesarios para aplicar un descuento por tipo
@Getter
@AllArgsConstructor
@Accessors(fluent = true) // Así los getters no llevan prefijo get
public class ApplyTypeDiscountCommand {

    private String tipo;
    private double descuento;
}