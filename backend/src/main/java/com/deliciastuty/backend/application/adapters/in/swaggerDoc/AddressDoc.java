package com.deliciastuty.backend.application.adapters.in.swaggerDoc;

import com.deliciastuty.backend.application.adapters.in.DTOs.address.AddAddressDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.address.AddAddressResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.RestErrorMessageDTO;
import com.deliciastuty.backend.application.domain.objects.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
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

import java.util.List;

@Tag(name = "Endereços")
public interface AddressDoc {

    @Operation(
            summary = "Adicionar novo endereço",
            description = """
                    Endpoint utilizado pelo próprio usuário autenticado para registrar um novo endereço ligado a sua conta.\s
                    
                    **Atenção:** O atributo `mainAddress` no body informa se esse é o endereço principal do usuário, se tiver algum outro endereço no banco de dados marcado como principal, ele será desmarcado (`mainAddress = false`) e esse novo virará o novo principal.\s
                    """,
            security = @SecurityRequirement(name = "bearerAuth"),
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AddAddressDTO.class),
                            examples = @ExampleObject(
                                    name = "Endereço comum",
                                    value = """
                                        {
                                          "street": "Rua das Flores",
                                          "number": "123A",
                                          "complement": "Apto 42",
                                          "neighborhood": "Centro",
                                          "city": "São Paulo",
                                          "state": "SP",
                                          "postalCode": "01001000",
                                          "mainAddress": true
                                        }
                                        """
                            )
                    )
            )

    )
    @ApiResponse(
            responseCode = "201",
            description = "O endereço foi recebido pela API e enviado com sucesso no banco de dados.",
            headers = @Header(
                    name = "Location",
                    description = "URL do novo endereço criado",
                    schema = @Schema(type = "string", example = "http://localhost/api/v1/address/123123")
            ),
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AddAddressResponseDTO.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Algum parâmetro do body foi enviado de forma incorreta",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    ResponseEntity<AddAddressResponseDTO> registerNewAddress(
            @RequestBody @Valid AddAddressDTO bodyDTO,
            @AuthenticationPrincipal(expression = "user") User user
    );

    @Operation(
            summary = "Busca de endereço por id",
            description = "Usa o Id informado na url e o bearer token do usuário para buscar um endereço no banco de dados",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(
            responseCode = "200",
            description = "Busca realizada com sucesso.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AddAddressResponseDTO.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = """
                    Não foi encontrado nenhum endereço.
                    
                    Os motivos podem ser:
                    - O id informado não existe na tabela de "address";
                    - O id informado até existe, porém não pertence ao usuário que está fazendo a requisição.
                    """,
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    public ResponseEntity<AddAddressResponseDTO> searchAddressById(
            @PathVariable("id") String id,
            @AuthenticationPrincipal(expression = "user") User user
    );

    @Operation(
            summary = "Listagem de todos os endereços do usuário",
            description = "Usa o token de acesso enviado na requisição para autenticar o usuário e buscar todos os endereços que pertencem a ele.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(
            responseCode = "200",
            description = "Busca realizada com sucesso.",
            content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = AddAddressResponseDTO.class)))
    )
    @ApiResponse(
            responseCode = "204",
            description = "Busca realizada com sucesso, porém usuário não possui nenhum endereço cadastrado.",
            content = @Content(mediaType = "application/json")
    )
    ResponseEntity<List<AddAddressResponseDTO>> searchAllAddressOfTheUser(@AuthenticationPrincipal(expression = "user") User user);
}
