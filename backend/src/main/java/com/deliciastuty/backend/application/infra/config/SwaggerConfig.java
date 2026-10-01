package com.deliciastuty.backend.application.infra.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Delicias da Tuty - API backend")
                        .version("1.0.0")
                        .description("Documentação dos end-points do backend.")
                        .contact(new Contact().name("Gabriel Florindo")));
    }
}
