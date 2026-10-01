package com.deliciastuty.backend.application.adapters.in.swaggerDoc;

import com.deliciastuty.backend.application.adapters.in.DTOs.AuthResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.LoginUserDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.RegisterUserDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.RestErrorMessageDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "Autenticação")
public interface AuthDoc {

    @Operation(
            summary = "Registrar novo usuário",
            description = "Recebe informações de um novo usuário e o registra no banco de dados, retornando junto seu nível e token de acesso"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Usuário registrado com sucesso no banco de dados.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AuthResponseDTO.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Algum parâmetro do body foi enviado de forma incorreta",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    @ApiResponse(
            responseCode = "409",
            description = "Já existe um usuário cadastrado no banco de dados com esse email ou cpf",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    ResponseEntity<AuthResponseDTO> registroUsuario(@RequestBody @Valid RegisterUserDTO body);

    @Operation(
            summary = "Autentica um usuário",
            description = "Recebe informações de login verifica a autenticidade no banco de dados, retornando junto seu nível e token de acesso"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Usuário autenticado com sucesso.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AuthResponseDTO.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Algum parâmetro do body foi enviado de forma incorreta",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    @ApiResponse(
            responseCode = "401",
            description = "Email ou senha incorretos.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    ResponseEntity<AuthResponseDTO> loginUsuario(@RequestBody @Valid LoginUserDTO body);
}
