package com.wgt.imt.architecture.infrastructures.configurations;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration de la documentation OpenAPI.
 * L'interface Swagger est disponible sur /swagger-ui.html une fois l'application lancée.
 */
@Configuration
public class OpenApiConfiguration {

    /**
     * Informations générales affichées en haut de la documentation.
     *
     * @return la description de l'API
     */
    @Bean
    public OpenAPI openApi() {
        return new OpenAPI().info(new Info()
                .title("BFB Location automobile")
                .description("Gestion des clients, des véhicules et des contrats de location")
                .version("1.0"));
    }
}
