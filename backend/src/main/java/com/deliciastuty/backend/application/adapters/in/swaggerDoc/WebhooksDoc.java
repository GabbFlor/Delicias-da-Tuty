package com.deliciastuty.backend.application.adapters.in.swaggerDoc;

import com.deliciastuty.backend.application.adapters.in.DTOs.RestErrorMessageDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.product.AddProductResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.webhooks.AddPaymentWebhookDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "Webhooks")
public interface WebhooksDoc {

    @Operation(
            summary = "Receber webhook de pagamento",
            description = """
                    Recebe requisições contendo informações sobre os links de pagamentos gerados, ***não devem ser consumidos no front-end***.
                    
                    Esse endpoint é consumido principalmente pelo gateway de pagamento implementado (nesse caso, Infinite pay), e seguindo a documentação do gateway, em "event_type" só são permitidos os seguintes valores:
                    - paid
                    - canceled
                    - refunded
                    
                    Informações importantes sobre indepondência e regras de negócio:
                    - Quando o evento for `paid` ou `canceled` e o pedido estiver com o status ***diferente*** de `PENDING_PAYMENT`, o webhook é ignorado (indica uma operação duplicada);
                    - Quando o evento for `refunded` e o pedido estiver com o status igual a `REFUNDED` ou `CANCELLED`, o webhook é ignorado (indica operação duplicada).
                    
                    Informações importantes sobre a lógica de estorno:
                    - **Pré-Saída (`PENDING_PAYMENT` ou `PREPARING`):** O pedido altera o status para `REFUNDED` e a quantidade dos produtos envolvidos é ***devolvida ao estoque*** (pois o produto não saiu da loja);
                    - **Pós-Saída (`DELIVERING` ou `FINISHED`):** O pedido altera o status para `REFUNDED`, porém o estoque ***NÃO é estornado*** (evita gerar falso estoque positivo, já que o produto saiu para entrega ou foi consumido).
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "O webhook foi recebido com sucesso e foi ou não tratado no banco de dados (em caso de cair na lógica de indepondencia, ainda retorna 200)."
    )
    @ApiResponse(
            responseCode = "422",
            description = "O valor enviado em 'event_type' foi diferente de `paid`, `canceled` ou `refunded`",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    public ResponseEntity<Void> receivePaymentWebhook(
            @RequestBody AddPaymentWebhookDTO bodyDTO
    );
}
