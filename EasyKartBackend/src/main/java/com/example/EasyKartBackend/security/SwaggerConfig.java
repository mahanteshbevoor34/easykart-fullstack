package com.example.EasyKartBackend.security;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
/**
 * Swagger / OpenAPI configuration for API documentation.
 * Secures all endpoints with Bearer JWT authentication.
 */
@Configuration
public class SwaggerConfig {
    private static final Logger log = LoggerFactory.getLogger(SwaggerConfig.class);
    @Bean
    public OpenAPI customOpenAPI() {
        log.info("Initializing Swagger OpenAPI configuration");
        return new OpenAPI()
                .info(new Info().title("Easy Kart API").version("1.0.0"))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")));
    }
    @Bean
    public GroupedOpenApi publicApi() {
        log.info("Registering Swagger API group: easykart");
        return GroupedOpenApi.builder()
                .group("easykart")
                .pathsToMatch("/**")
                .build();
    }
}