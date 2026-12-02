package com.deliciastuty.backend.application.infra.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    private static final List<String> ENDPOINT_ORDER = List.of(
            "/v1/auth/register",
            "/v1/auth/login",
            "/v1/auth/login/mfa/challenge",
            "/v1/auth/logout",
            "/v1/auth/mfa/setup",
            "/v1/auth/mfa/confirm",

            "/v1/product",
            "/v1/product/{id}",

            "/v1/address",
            "/v1/address/{id}",

            "/v1/shipping/calculate",

            "/v1/cart/items",
            "/v1/cart",
            "/v1/cart/items/{productId}",

            "/v1/order",
            "/v1/order/{id}",
            "/v1/order/{id}/advance-status",

            "/v1/dashboard",

            "/v1/webhooks/payment"
    );

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .servers(List.of(
                        new Server().url("https://deliciasdatuty.com.br/api").description("Servidor de produção (HTTPS)"),
                        new Server().url("http://localhost/api").description("Servidor de desenvolvimento (HTTP)")
                ))
                .info(new Info()
                        .title("Delicias da Tuty - API backend")
                        .version("1.0.0")
                        .description("Documentação dos end-points do backend.")
                        .contact(new Contact().name("Gabriel Florindo")))
                .tags(List.of(
                        new Tag().name("Autenticação").description("Endpoints para login e cadastro de usuários."),
                        new Tag().name("Produtos").description("Endpoints para gerenciar e consultar produtos"),
                        new Tag().name("Endereços").description("Endpoints para gerenciar e consultar endereços de usuários individualmente."),
                        new Tag().name("Fretes").description("Endpoints para calcular valores de frete."),
                        new Tag().name("Carrinho").description("Endpoints para gerenciar itens e quantidades de itens no carrinho do usuário."),
                        new Tag().name("Pedidos").description("Endpoints para criar e gerenciar pedidos de um ou mais itens do cardápio."),
                        new Tag().name("Dashboard").description("Endpoints com os dados do painel administrativo."),
                        new Tag().name("Webhooks").description("Endpoints que recebem webhooks diversos.")
                ))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }

    @Bean
    public OpenApiCustomizer sortEndpointsCustomizer() {
        return openApi -> {
            Paths paths = openApi.getPaths();
            if (paths == null) return;

            Paths sortedPaths = new Paths();

            ENDPOINT_ORDER.stream()
                    .filter(paths::containsKey)
                    .forEach(path -> sortedPaths.addPathItem(path, paths.remove(path)));

            paths.forEach(sortedPaths::addPathItem);

            openApi.setPaths(sortedPaths);
        };
    }
}
