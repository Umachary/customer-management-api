package com.example.customermanagement.config;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.*;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;
@Configuration
public class OpenApiConfig {
    @Value("${server.port:8080}") private int serverPort;
    @Bean
    public OpenAPI customerManagementOpenAPI() {
        return new OpenAPI()
            .info(new Info().title("Customer Management API")
                .description("REST API for managing customers with CRUD, tier calculation (BRONZE/SILVER/GOLD/PLATINUM), search, and pagination.")
                .version("1.0.0")
                .contact(new Contact().name("API Support").email("support@example.com"))
                .license(new License().name("MIT").url("https://opensource.org/licenses/MIT")))
            .servers(List.of(new Server().url("http://localhost:" + serverPort).description("Local dev")));
    }
}
