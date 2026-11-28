package com.deliciastuty.backend.application.adapters.in.swaggerDoc;

import com.deliciastuty.backend.application.adapters.in.DTOs.RestErrorMessageDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.dashboard.DashboardResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Tag(name = "Dashboard")
public interface DashboardDoc {
    @Operation(
            summary = "Busca os dados do painel administrativo",
            description = """
                    Retorna todos os dados que alimentam a tela de dashboard do painel web em uma única requisição:
                    
                    - `summary`: cards do topo (receita, pedidos, ticket médio e clientes do mês de referência, cada um com a variação percentual em relação ao mês anterior);
                    - `topSellingProducts`: os 10 produtos mais vendidos (soma das quantidades);
                    - `revenueByCategory`: faturamento por categoria de produto, com o percentual de cada uma sobre o total;
                    - `monthlyRevenueHistory`: receita mês a mês (sempre retorna `months` pontos, meses sem vendas vêm com valor 0).
                    
                    ***Importante:***
                    - Só entram nas contas pedidos já pagos (`PREPARING`, `DELIVERING` e `FINISHED`). Pedidos `PENDING_PAYMENT`, `CANCELLED` e `REFUNDED` são ignorados;
                    - `topSellingProducts` e `revenueByCategory` consideram o mesmo período do `monthlyRevenueHistory` (dos últimos `months` meses até o mês de referência);
                    - `revenueByCategory` é calculado em cima dos itens dos pedidos (não inclui frete), já a receita dos cards e do histórico usa o valor total do pedido;
                    - `growthPercentage` retorna `null` quando o mês anterior não teve nenhuma venda (não há base para comparar).
                    
                    **Atenção:** Requer perfil de acesso **ADMIN**.
                    """,
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(
            responseCode = "200",
            description = "Dados do dashboard retornados com sucesso.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = DashboardResponseDTO.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "O parâmetro `date` não está no formato `YYYY-MM-DD` ou o `months` está fora do intervalo permitido (1 a 24).",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestErrorMessageDTO.class))
    )
    @ApiResponse(
            responseCode = "403",
            description = "Usuário não autenticado ou sem permissão o suficiente para acessar o recurso.",
            content = @Content(mediaType = "application/json")
    )
    ResponseEntity<DashboardResponseDTO> getDashboard(
            @Parameter(
                    description = "Define o mês/ano de referência dos cards e o último mês do histórico (formato `YYYY-MM-DD`). Se omitido, usa a data atual.",
                    example = "2026-09-01"
            )
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,

            @Parameter(
                    description = "Quantidade de meses retornados no gráfico de receita mensal (de 1 a 24).",
                    example = "5"
            )
            @RequestParam(required = false, defaultValue = "5") Integer months
    );
}
