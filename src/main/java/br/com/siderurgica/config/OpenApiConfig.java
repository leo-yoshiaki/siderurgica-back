package br.com.siderurgica.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI producaoBobinasOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Ordens de Produção de Bobinas")
                        .version("v1")
                        .description("Modulo REST para acompanhamento de ordens de produção de bobinas de aço."));
    }
}
