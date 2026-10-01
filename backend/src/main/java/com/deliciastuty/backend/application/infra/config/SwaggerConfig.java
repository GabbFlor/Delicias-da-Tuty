package com.deliciastuty.backend.application.infra.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Delicias da Tuty - API backend")
                        .version("1.0.0")
                        .description("Documentação dos end-points do backend.")
                        .contact(new Contact().name("Gabriel Florindo")))
                .tags(List.of(
                        new Tag().name("Autenticação").description("Endpoints para login e cadastro de usuários."),
                        new Tag().name("Produtos").description("Endpoints para gerenciar e consultar produtos"),
                        new Tag().name("Endereços").description("Endpoints para gerenciar e consultar endereços de usuários individualmente.")
                ))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
