package com.linkflow.linkflow;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.servers.Server;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {

        final String securitySchemeName = "bearerAuth";

        Server productionServer = new Server();
        productionServer.setUrl("https://linkflow-production-09790e38.up.railway.app");
        productionServer.setDescription("Production Server");

        return new OpenAPI()
                .addServersItem(productionServer)
                .components(
                    new Components()
                        .addSecuritySchemes(
                            securitySchemeName,
                            new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                        )
                )
                .addSecurityItem(
                    new SecurityRequirement()
                        .addList(securitySchemeName)
                );
    }
}