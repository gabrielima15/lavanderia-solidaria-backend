package br.gov.lavanderiasolidaria.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI lavanderiaOpenAPI() {
        return new OpenAPI().info(new Info()
            .title("API Lavanderia Solidária")
            .version("v1")
            .description("API para gerenciamento dos atendimentos e regras operacionais da lavanderia."));
    }
}
