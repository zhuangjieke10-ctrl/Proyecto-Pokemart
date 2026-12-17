package es.etg.daw.dawes.store.promotion.infraestructure.web.rest.controller;

import es.etg.daw.dawes.store.pokemon.infraestructure.web.rest.dto.PokemonResponse;
import es.etg.daw.dawes.store.promotion.application.command.ApplyTypeDiscountCommand;
import es.etg.daw.dawes.store.promotion.application.service.ApplyTypeDiscountService;
import es.etg.daw.dawes.store.promotion.infraestructure.mapper.PromotionMapper;
import es.etg.daw.dawes.store.promotion.infraestructure.web.rest.dto.PromotionResponse;
import es.etg.daw.dawes.store.promotion.infraestructure.web.rest.dto.TypeDiscountRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/promotions")
@RequiredArgsConstructor
@Tag(
        name = "Pokémon Promotions",
        description = "Endpoints para gestionar campañas promocionales sobre el catálogo de Pokémon"
)
public class PromotionController {

    private final String MSG_SUMMARY = "Aplicar descuento por tipo de Pokémon";
    private final String MSG_DESCRIPTION = "Consulta el catálogo mediante RestClient, rebaja el precio de los Pokémon del tipo indicado y actualiza cada recurso.";

    private final String CODE_EXITO = "200";
    private final String CODE_ERROR = "400";

    private final String MSG_DESCRIPTION_CODE_EXITO = "Descuento aplicado correctamente";
    private final String MSG_DESCRIPTION_CODE_ERROR = "Datos de entrada inválidos";

    private final String URI_POST = "/type-discount";

    private final ApplyTypeDiscountService applyTypeDiscountService;
    private final PromotionMapper promotionMapper;

    @Operation(
            summary = MSG_SUMMARY,
            description = MSG_DESCRIPTION
    )
    @ApiResponses({
            @ApiResponse(responseCode = CODE_EXITO, description = MSG_DESCRIPTION_CODE_EXITO),
            @ApiResponse(responseCode = CODE_ERROR, description = MSG_DESCRIPTION_CODE_ERROR)
    })
        @PostMapping(URI_POST)
        public ResponseEntity<PromotionResponse> applyTypeDiscount(
                @Valid @RequestBody TypeDiscountRequest request) {

        ApplyTypeDiscountCommand comando = promotionMapper.toCommand(request);
        int afectados = applyTypeDiscountService.applyDiscount(comando).size();

        return ResponseEntity.ok(promotionMapper.toResponse(comando, afectados));        }
}