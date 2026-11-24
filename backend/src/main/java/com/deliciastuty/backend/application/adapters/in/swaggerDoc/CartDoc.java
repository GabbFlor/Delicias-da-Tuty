package com.deliciastuty.backend.application.adapters.in.swaggerDoc;

import com.deliciastuty.backend.application.adapters.in.DTOs.RestErrorMessageDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.address.AddAddressResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.cart.AddCartItemDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.cart.CartResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.cart.UpdateCartItemDTO;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "Carrinho")
public interface CartDoc {

    @Operation(
            summary = "Busca o carrinho do usuário",
            description = """
                    Usa o token JWT para identificar o usuário e buscar o seu carrinho.
                    
                    Detalhes importantes:
                    - O preço total do carrinho é calculado em tempo real;
                    - Produtos apagados ou desativados são removidos do carrinho automaticamente.
                    """,
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(
            responseCode = "200",
            description = "Carrinho recuperado com sucesso.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = CartResponseDTO.class))
    )
    public ResponseEntity<CartResponseDTO> getCart(
            @AuthenticationPrincipal(expression = "user") User user
    );

    @Operation(
            summary = "Adiciona um item no carrinho",
            description = """
                    Caso o item não exista no carrinho, ele é adicionado como um novo item com a quantidade definida.
                    
                    Caso o item já exista no carrinho, a quantidade informada é ***somada*** à quantidade já existente no carrinho.
                    
                    ***Importante:***
                    - Esse endpoint possui validação de estoque, e irá retornar um erro caso uma quantidade maior do que a que tem em estoque seja solicitada.
                    """,
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(
            responseCode = "200",
            description = "Item adicionado ao carrinho com sucesso.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = CartResponseDTO.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "O produto com o id informado não foi encontrado.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    @ApiResponse(
            responseCode = "422",
            description = "A quantidade solicitada ultrapassa a que tem em estoque.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    public ResponseEntity<CartResponseDTO> addItem(
            @RequestBody @Valid AddCartItemDTO bodyDTO,
            @AuthenticationPrincipal(expression = "user") User user
    );

    @Operation(
            summary = "Define a quantidade de um item no carrinho",
            description = """
                Diz a quantidade final daquele item no carrinho, exemplo:

                "quantity: 3" -> Deixa o item com 3 unidades.

                ***Importante:***
                - Caso a quantidade definida seja = 0, o produto é ***excluído*** do carrinho.
                Esse endpoint possui validação de estoque, e irá retornar um erro caso uma quantidade maior do que a que tem em estoque seja solicitada.
            """,
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(
            responseCode = "200",
            description = "Quantidade atualizada com sucesso.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = CartResponseDTO.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "O produto com o id informado não foi encontrado.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    @ApiResponse(
            responseCode = "422",
            description = "A quantidade solicitada ultrapassa a que tem em estoque.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    public ResponseEntity<CartResponseDTO> updateItem(
            @PathVariable("productId") String productId,
            @RequestBody @Valid UpdateCartItemDTO bodyDTO,
            @AuthenticationPrincipal(expression = "user") User user
    );

    @Operation(
            summary = "Remove um item do carrinho",
            description = """
                    o item do carrinho por completo, independente da quantidade.
                    
                    ***Importante:***
                    Nesse endpoint não possui verificação de existencia no id do item solicitado para exclusão, isso para garantir indepondência (tipo, o usuário clicou 2x rápido demais no botão de escluir).
                    """,
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(
            responseCode = "200",
            description = "Item removido do carrinho com sucesso.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = CartResponseDTO.class))
    )
    public ResponseEntity<CartResponseDTO> removeItem(
            @PathVariable("productId") String productId,
            @AuthenticationPrincipal(expression = "user") User user
    );

    @Operation(
            summary = "Limpa o carrinho",
            description = "Remove todos os itens do carrinho, sem exceção",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(
            responseCode = "204",
            description = "Carrinho limpo."
    )
    public ResponseEntity<Void> clearCart(
            @AuthenticationPrincipal(expression = "user") User user
    );
}
