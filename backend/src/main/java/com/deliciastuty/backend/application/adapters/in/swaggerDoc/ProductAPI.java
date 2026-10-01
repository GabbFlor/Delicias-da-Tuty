package com.deliciastuty.backend.application.adapters.in.swaggerDoc;

import com.deliciastuty.backend.application.adapters.in.DTOs.AddProductResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@Tag(name = "Produtos", description = "Endpoints para gerenciar e consultar produtos")
public interface ProductAPI {

    @Operation(
            summary = "Busca produtos com filtros e paginação",
            description = "Retorna somente produtos ativos no banco de dados, podendo ser filtrados por nome, valor mínimo e máximo, e pelo tipo."
    )
    @ApiResponse(responseCode = "200", description = "Busca realizada com sucesso.")
    @ApiResponse(responseCode = "400", description = "Algum filtro da busca foi utilizado de forma incorreta")
    ResponseEntity<Page<AddProductResponseDTO>> searchProductsPaginated(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) BigDecimal minValue,
            @RequestParam(required = false) BigDecimal maxValue,
            @RequestParam(required = false) String type,
            @PageableDefault(page = 0, size = 10, sort = "name", direction = Sort.Direction.ASC) Pageable pageable
    );
}
