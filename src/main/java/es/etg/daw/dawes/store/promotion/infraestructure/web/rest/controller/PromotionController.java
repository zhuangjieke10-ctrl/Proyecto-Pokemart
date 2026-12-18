package es.etg.daw.dawes.store.promotion.infraestructure.web.rest.controller;

import es.etg.daw.dawes.store.pokemon.infraestructure.web.rest.dto.PokemonResponse;
import es.etg.daw.dawes.store.promotion.application.command.ApplyTypeDiscountCommand;
import es.etg.daw.dawes.store.promotion.application.result.PromotionResult;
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

        private final ApplyTypeDiscountService applyTypeDiscountService;
        private final PromotionMapper promotionMapper;

        @Operation(
                summary = "Aplicar descuento por tipo de Pokémon",
                description = "Consulta el catálogo mediante RestClient, rebaja el precio de los Pokémon del tipo indicado y actualiza cada recurso."
        )
        @ApiResponses({
                @ApiResponse(responseCode = "200", description = "Descuento aplicado correctamente"),
                @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos")
        })
        @PostMapping("/type-discount")
        public ResponseEntity<PromotionResponse> applyTypeDiscount(
                @Valid @RequestBody TypeDiscountRequest request) {

        ApplyTypeDiscountCommand comando = promotionMapper.toCommand(request);

        PromotionResult resultado = applyTypeDiscountService.applyDiscount(comando);

        PromotionResponse response = promotionMapper.toResponse(resultado);

        return ResponseEntity.ok(response);
        }
}