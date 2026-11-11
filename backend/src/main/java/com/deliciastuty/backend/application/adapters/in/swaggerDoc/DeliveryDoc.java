package com.deliciastuty.backend.application.adapters.in.swaggerDoc;

import com.deliciastuty.backend.application.adapters.in.DTOs.address.AddAddressResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.delivery.CalcDeliveryFeeDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.delivery.CalcDeliveryFeeResponseDTO;
import com.deliciastuty.backend.application.domain.objects.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "Fretes")
public interface DeliveryDoc {
    @Operation(
            summary = "Calcula o valor do frete",
            description = """
                    Calcula o valor do frete com base na distância e tempo estimado de entrega.
                    
                    ***Importante:***
                    O formato dos retornos são:
                    - deliveryFee -> decimal (valor monetário);
                    - distance -> decimal (valor em KMs);
                    - duration -> inteiro (em minutos);
                    """,
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(
            responseCode = "200",
            description = "Cálculo realizado com sucesso.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = CalcDeliveryFeeResponseDTO.class))
    )
    public ResponseEntity<CalcDeliveryFeeResponseDTO> calcShipping(
            @RequestBody @Valid CalcDeliveryFeeDTO bodyDTO,
            @AuthenticationPrincipal(expression = "user") User user
    );
}
