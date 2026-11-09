package com.deliciastuty.backend.application.adapters.in.swaggerDoc;

import com.deliciastuty.backend.application.adapters.in.DTOs.*;
import com.deliciastuty.backend.application.adapters.in.DTOs.auth.*;
import com.deliciastuty.backend.application.domain.objects.User;
import dev.samstevens.totp.exceptions.QrGenerationException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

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
            summary = "1° etapa de login, autenticação com email e senha",
            description = """
                    Recebe informações de login verifica a autenticidade no banco de dados, retornando junto seu nível e token de acesso
                    
                    **Atenção**: \n
                    O login é limitado a 10 tentativas, e após atingir esse limite é necessário esperar 10 minutos para tentar novamente 
                    (a contagem de tentativas é reiniciada após um login bem sucedido).
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Usuário autenticado com sucesso.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AuthResponseDTO.class))
    )
    @ApiResponse(
            responseCode = "202",
            description = "Usuário reconhecido, porém precisa passar pela 2° etapa de autenticação para entrar na conta.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = MFARequiredResponseDTO.class))
    )
    @ApiResponse(
            responseCode = "429",
            description = "Muitas tentativas, aguarde o tempo indicado no body de resposta e tente novamente.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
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
    ResponseEntity<?> loginUsuario(@RequestBody @Valid LoginUserDTO body, HttpServletRequest request);

    @Operation(
            summary = "End point de logout do usuário",
            description = """
                    Recebe o token do usuário e coloca ele em uma "black_list" para revogar a sua sessão, desta forma, após um logout
                    ninguém poderia usar o token do usuário para se passar por ele, já que o token estaria na black list
                    
                    ***Importante:*** \n
                    Não é necessário enviar nada, apenas o próprio token no header de autenticação como todos os outros endpoints já basta.
                    """,
            security = @SecurityRequirement(name = "bearerAuth")

    )
    @ApiResponse(
            responseCode = "204",
            description = "Token revogado com sucesso e movido para a black list."
    )
    public ResponseEntity<Void> logoutUser(@Parameter(hidden = true) @RequestHeader("Authorization") String authHeader);

    @Operation(
            summary = "Solicita ativação do MFA para o usuário autenticado",
            description = "Recebe informações do usuário via token JWT e usa essas informações para iniciar o processo de ativação do MFA",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(
            responseCode = "200",
            description = "Processo iniciado com sucesos.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = MFASetupResponseDTO.class))
    )
    @ApiResponse(
            responseCode = "409",
            description = "Usuário já tem o MFA ativado.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    ResponseEntity<MFASetupResponseDTO> ativandoMFA(@AuthenticationPrincipal(expression = "user") User user) throws QrGenerationException;

    @Operation(
            summary = "Confirma MFA para usuário autenticado",
            description = """
                    Verifica se o código enviado pelo usuário bate com a criptografia 
                    do MFA, se bater retorna 6 códigos de recuperação (exibidos uma única vez) 
                    e ativa o MFA oficialmente para o usuário.
                    \n
                    Esses códigos de recuperação podem ser utilizados para o usuário acessar a conta em
                    caso de perda de celular.
                    
                    **Atenção**: \n
                    A confirmação de MFA é limitada a 5 tentativas, e após atingir esse limite é necessário esperar 15 
                    minutos para tentar novamente (a contagem de tentativas é reiniciada após um login bem sucedido).
                    """,
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(
            responseCode = "200",
            description = "MFA ativado com sucesso.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = MFAConfirmSetupResponseDTO.class))
    )
    @ApiResponse(
            responseCode = "429",
            description = "Muitas tentativas, aguarde o tempo indicado no body de resposta e tente novamente.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "O código MFA está incorreto ou o usuário não iniciou o processo de setup do MFA.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    public ResponseEntity<MFAConfirmSetupResponseDTO> confirmandoMFA(
            @AuthenticationPrincipal(expression = "user") User user,
            @RequestBody @Valid MFAChallengeConfirmDTO bodyDTO,
            HttpServletRequest request
    );

    @Operation(
            summary = "2° etapa de login, desafio MFA",
            description = """
                    Recebe um token (retornado do endpoint ```/auth/login```) e o código que o usuário recebeu no aplicativo de autenticador
                    (google authenticator, microsoft authenticator...), verifica a validade do código comparando com a chave criptografada no banco.
                    Se o código e o token forem válidos, retorna o JWT de acesso para o usuário utilizar nas outras requisições, se não, retorna erro.
                    
                    **Atenção**: \n
                    O desafio de MFA é limitado a 5 tentativas, e após atingir esse limite é necessário esperar 15 
                    minutos para tentar novamente (a contagem de tentativas é reiniciada após um login bem sucedido).
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Desafio de MFA concluído com sucesso.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AuthResponseDTO.class))
    )
    @ApiResponse(
            responseCode = "429",
            description = "Muitas tentativas, aguarde o tempo indicado no body de resposta e tente novamente.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "O código MFA está incorreto ou o token é inválido ou expirado.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    ResponseEntity<AuthResponseDTO> mfaChallenge(
            @RequestBody @Valid MFAChallengeDTO body,
            HttpServletRequest request
    );

    @Operation(
            summary = "Recuperação de conta com MFA ativo",
            description = """
                    Deve ser utilizado pelo usuário quando o MFA está ativo, porém ele perdeu o celular ou o dispotivo em que ele poderia ver o código
                    requisitado no endpoint ```/login/mfa/challenge```.
                    \n
                    Recebe um dos recovery codes retornados uma única vez no end-point ```/mfa/confirm``` e o token de MFA retornado pela rota de login
                    (1° etapa de autenticação).
                    \n\n
                    **Atenção:**\n
                    - Importante deixar claro para o usuário que esses recovery codes são de **uso único**, então após usado uma vez, não é possível 
                    utilizar o mesmo código novamente. Caso o usuário precise usar novamente o endpoint, deve usar um dos 5 códigos restantes ou 
                    desativar e reativar o MFA para receber novos códigos. Por isso esse endpoint é tratado como um **"método de recuperação de conta"**;;
                    
                    - A recuperação por recovery code usa o mesmo contador de rate limiter do que os end-points de MFA, portanto é limitada a 5 tentativas, 
                    e após atingir esse limite é necessário esperar 15 minutos para tentar novamente (a contagem de tentativas é reiniciada após um login 
                    bem sucedido).
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "O recovery code foi reconhecido e consequentemente desabilitado com sucesso.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AuthResponseDTO.class))
    )
    @ApiResponse(
            responseCode = "429",
            description = "Muitas tentativas, aguarde o tempo indicado no body de resposta e tente novamente.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "O recovery code já foi utilizado ou não foi encontrado no banco de dados.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AuthResponseDTO.class))
    )
    ResponseEntity<AuthResponseDTO> useRecoveryToken(
            @RequestBody @Valid MFARecoveryDTO body,
            HttpServletRequest request
    );

    @Operation(
            summary = "Desativação de MFA",
            description = """
                    Aqui deve ser enviado ou o code TOTP (google authenticator, microsoft authenticator...) ou um recovery code 
                    (apenas um dos dois, se não retorna erro 400), a aplicação vai receber um desses dois e vai verificar se ele é 
                    válido no banco de dados, se for válido vai fazer o processo de desabilitar o MFA (deletar todos os recovery codes 
                    e a secret de MFA do usuário).
                    
                    **Atenção**: \n
                    O processo de desativação de MFA é limitado a 5 tentativas, e após atingir esse limite é necessário esperar 15 
                    minutos para tentar novamente (a contagem de tentativas é reiniciada após um login bem sucedido).
                    """,
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(
            responseCode = "204",
            description = "O MFA foi desabilitado com sucesso.",
            content = @Content(mediaType = "application/json")
    )
    @ApiResponse(
            responseCode = "429",
            description = "Muitas tentativas, aguarde o tempo indicado no body de resposta e tente novamente.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Recovery code ou code TOTP inválido.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AuthResponseDTO.class))
    )
    public ResponseEntity<Void> disableMfa(
            @AuthenticationPrincipal(expression = "user") User user,
            @RequestBody @Valid MFADisableDTO body,
            HttpServletRequest request
    );
}
