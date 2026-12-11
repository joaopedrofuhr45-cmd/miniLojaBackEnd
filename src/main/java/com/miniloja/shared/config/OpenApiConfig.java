package com.miniloja.shared.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI openApi() {
        return new OpenAPI()
                .info(new Info().title("MiniLoja API").version("v1")
                        .description("API REST da MiniLoja. Faça login em /api/auth/login: o cookie fica no navegador."));
    }
}
