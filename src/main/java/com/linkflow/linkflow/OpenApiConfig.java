package com.linkflow.linkflow;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {

        Server productionServer = new Server();
        productionServer.setUrl(
            "https://linkflow-production-09790e38.up.railway.app"
        );
        productionServer.setDescription("Production Server");

        Server localServer = new Server();
        localServer.setUrl("http://localhost:8080");
        localServer.setDescription("Local Development Server");

        return new OpenAPI()
                .info(new Info()
                        .title("LinkFlow API")
                        .version("1.0.0")
                        .description("URL Shortener API with Authentication and Analytics"))
                .servers(List.of(productionServer, localServer));
    }
}