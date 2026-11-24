package com.deliciastuty.backend.application.adapters.in.swaggerDoc;

import com.deliciastuty.backend.application.adapters.in.DTOs.RestErrorMessageDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.address.AddAddressDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.address.AddAddressResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.order.CreateOrderDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.order.CreateOrderResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.order.GetOrderResponseDTO;
import com.deliciastuty.backend.application.domain.objects.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "Pedidos")
public interface OrderDoc {
    @Operation(
            summary = "Criar um novo pedido",
            description = """
                    Endpoint utilizado pelo próprio usuário autenticado para gerar um pedido de produtos\s
                    
                    Após ter enviado a request, a quantidade de cada produto solicitado será subtraída no banco de dados, e retornará o link para o usuário efetuar o pagamento.\s
                    
                    Caso o usuário não efetue o pagamento por qualquer motivo, a operação será cancelada e o estoque de produtos voltará a ser marcado como disponível no banco de dados.
                    
                    ***Explicando sobre o body:***
                    - Os objetos dentro do array "data" são os produtos que fazem parte do pedido, apenas é necessário informar o id do produto e a quantidade que o cliente quer;
                    - O campo "deliveryType" aceita apenas `DELIVERY` ou `PICKUP`;
                    - Quando "deliveryType" for igual a `DELIVERY`, é obrigatório que o usuário já tenha algum endereço cadastrado e também é obrigatório que ele informe o id desse endereço, se não retornará código 422.
                    """,
            security = @SecurityRequirement(name = "bearerAuth")

    )
    @ApiResponse(
            responseCode = "201",
            description = "O pedido foi recebido pela API e e o link de pagamento foi gerado com sucesso.",
            headers = @Header(
                    name = "Location",
                    description = "URL do novo pedido solicitado",
                    schema = @Schema(type = "string", example = "http://localhost/api/v1/order/123123")
            ),
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = CreateOrderResponseDTO.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "O endereço ou produto com o id informado não foi encontrado.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    @ApiResponse(
            responseCode = "422",
            description = """
                    Esse código HTTP é retornado em 2 ocasiões:
                    
                    - Algum produto foi solicitado com uma quantidade maior do que a que tem em estoque.
                    - O usuário marcou o "Delivery Type" do pedido como "DELIVERY" e ainda não adicionou nenhum endereço na API (pode ser usado para informa-lo que precisa adicionar).
                    """,
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    ResponseEntity<CreateOrderResponseDTO> createNewOrder(
            @RequestBody @Valid CreateOrderDTO bodyDTO,
            @AuthenticationPrincipal(expression = "user") User user
    );

    @Operation(
            summary = "Buscar um pedido pelo id",
            description = """
                    End-point que pode ser usado tanto pelo usuário quanto pelo administrador para buscar informações sobre um pedido específico. Ele retorna:
                    
                    - Informações sobre o pedido em si (id, status, valor...);
                    - Lista de produtos do pedido (valor de cada um no ***momento da compra***, quantidade e mais algumas informações).
                    
                    ***Importante:***
                    Caso o usuário que está requisitando seja um `ADMIN`, ele poderá ver qualquer pedido (independente de qual usuário seja o dono do pedido). Porém, caso o usuário seja do tipo `USER`, só poderá encontrar um pedido se ele for o dono (caso o pedido exista mas não for dele, retornará 404)
                    """,
            security = @SecurityRequirement(name = "bearerAuth")

    )
    @ApiResponse(
            responseCode = "200",
            description = "O pedido foi encontrado com sucesso.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = GetOrderResponseDTO.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "O pedido não foi econtrado, ou o usuário é do tipo `USER` e não é dono do pedido.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    public ResponseEntity<GetOrderResponseDTO> searchOrderById(
            @PathVariable("id") String id,
            @AuthenticationPrincipal(expression = "user") User user
    );

    @Operation(
            summary = "Atualiza o pedido para o próximo status",
            description = """
                    End-point que é utilizado apenas pelo usuário ***administrador*** e que serve para atualizar o pedido para o próximo status de produção.
                    
                    Só pode ser utilizado a partir do momento que o pedido é pago e seu status muda para "PAYMENT", caso o contrário, retorna 409.
                    
                    A lógica funciona dessa forma:
                    
                    Se for pedido com DeliveryType = PICKUP:
                    - Preparing -> Finished
                    
                    Se for pedido com DeliveryType = DELIVERY:
                    - Preparing -> Delivering -> Finished
                    """,
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(
            responseCode = "200",
            description = "O status do pedido foi atualizado com sucesso.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = CreateOrderResponseDTO.class))
    )
    @ApiResponse(
            responseCode = "409",
            description = "Tentativa de mudar o status do pedido antes do pagamento dele ser confirmado (isso não é permitido pois nesse momento ele é controlado pelo webhook do gateway de pagamento).",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    public ResponseEntity<CreateOrderResponseDTO> updateOrderStatus(
            @PathVariable("id") String id
    );
}
