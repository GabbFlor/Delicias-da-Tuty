package com.deliciastuty.backend.application.adapters.in.swaggerDoc;

import com.deliciastuty.backend.application.adapters.in.DTOs.product.AddProductDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.product.AddProductResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.RestErrorMessageDTO;
import com.deliciastuty.backend.application.domain.enums.ProductType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@Tag(name = "Produtos")
public interface ProductDoc {

    @Operation(
            summary = "Adicionar novo produto",
            description = """
                    Recebe informações de um novo produto no banco de dados.
                    
                    **Tipos de produto permitidos (`type`):**
                    * **Doces:** `SWEET_PIE`, `CAKE`, `TRUFFLE`, `ITALIAN_STRAW`, `POT_CAKE`, `BROWNIE`, `HONEY_BREAD`, `BRIGADEIRO`
                    * **Salgados:** `SAVORY_PIE`, `EMPADA`
                    
                    **Atenção:** Requer perfil de acesso **ADMIN**.""",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(
            responseCode = "201",
            description = "O produto foi recebido pela API e enviado com sucesso no banco de dados.",
            headers = @Header(
                    name = "Location",
                    description = "URL do novo produto criado",
                    schema = @Schema(type = "string", example = "http://localhost/api/v1/product/123123")
            ),
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AddProductResponseDTO.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Algum parâmetro do body foi enviado de forma incorreta",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    @ApiResponse(
            responseCode = "403",
            description = "Usuário não autenticado ou sem permissão o suficiente para acessar o recurso.",
            content = @Content(mediaType = "application/json")
    )
    ResponseEntity<AddProductResponseDTO> registerNewProduct(
            @RequestBody @Valid AddProductDTO bodyDTO
    );


    @Operation(
            summary = "Busca produtos com filtros e paginação",
            description = """
                    Retorna somente produtos ativos no banco de dados, podendo ser filtrados por nome, valor mínimo e máximo, e pelo tipo.
                    
                    ***Importante:***
                    Sobre a imagem do produto, da forma que ela retorna (/uploads/products/3bf[...].jpg) só funcionará direto na tag imagem do frontend se ele estiver rodando dentro do docker compose.
                    
                    Caso o frontend esteja rodando fora do container, será necessário adicionar a url da aplicação antes do "/uploads" ficando algo como "http://localhost/uploads...", porém se estiver dentro do container, apenas colocar "/uploads" dentro da tag <img> já basta para funcionar.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Busca realizada com sucesso.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Page.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Algum filtro da busca foi utilizado de forma incorreta",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    @ApiResponse(
            responseCode = "403",
            description = "Usuário não autenticado",
            content = @Content(mediaType = "application/json")
    )
    ResponseEntity<Page<AddProductResponseDTO>> searchProductsPaginated(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) BigDecimal minValue,
            @RequestParam(required = false) BigDecimal maxValue,
            @RequestParam(required = false) ProductType type,
            @ParameterObject @PageableDefault(page = 0, size = 10, sort = "name", direction = Sort.Direction.ASC) Pageable pageable
    );

    @Operation(
            summary = "Busca um único produto",
            description = """
                    Retorna um único produto filtrando-o por seu id.
                    
                    ***Importante:***
                    Sobre a imagem do produto, da forma que ela retorna (/uploads/products/3bf[...].jpg) só funcionará direto na tag imagem do frontend se ele estiver rodando dentro do docker compose.
                    
                    Caso o frontend esteja rodando fora do container, será necessário adicionar a url da aplicação antes do "/uploads" ficando algo como "http://localhost/uploads...", porém se estiver dentro do container, apenas colocar "/uploads" dentro da tag <img> já basta para funcionar.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Busca realizada com sucesso.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AddProductResponseDTO.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Não foi encontrado nenhum produto com o id informado.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    @ApiResponse(
            responseCode = "403",
            description = "Usuário não autenticado",
            content = @Content(mediaType = "application/json")
    )
    ResponseEntity<AddProductResponseDTO> searchProductById(@PathVariable("id") String id);

    @Operation(
            summary = "Edita um produto",
            description = "Edita um produto inteiramente no banco de dados utilizando seu id como referência.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(
            responseCode = "200",
            description = "Produto editado com sucesso.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AddProductResponseDTO.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Produto não encontrado com o id informado.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    ResponseEntity<AddProductResponseDTO> editProductById(
            @PathVariable("id") String id,
            @RequestBody @Valid AddProductDTO bodyDTO
    );

    @Operation(
            summary = "Adiciona imagem para um produto",
            description = "Atualiza ou adiciona a imagem de um produto",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(
            responseCode = "200",
            description = "Imagem adicionada com sucesso.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = AddProductResponseDTO.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Formato de imagem inválido.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    ResponseEntity<AddProductResponseDTO> uploadProductImage(
            String id,
            @Parameter(description = "Arquivo de imagem (JPEG, PNG ou WEBP)") MultipartFile file
    );
}
