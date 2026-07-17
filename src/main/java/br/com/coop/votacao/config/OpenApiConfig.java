package br.com.coop.votacao.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("Votação API")
                .version("v1")
                .description("API REST para cadastro de pautas, abertura de sessões de votação, "
                        + "registro de votos de associados e contabilização de resultados."));
    }
}