package com.dernek.yonetim.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger UI ve OpenAPI dokümantasyonu. Login'den dönen token'ı "Authorize" ile girerek diğer API'leri test edebilirsiniz.
 */
@Configuration
public class OpenApiConfig {

    private static final String BEARER_AUTH = "bearerAuth";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Dernek Üye Kayıt Sistemi API")
                        .version("1.0")
                        .description("Üye, üyelik durumu ve aidat yönetimi. Önce POST /api/auth/login ile giriş yapın, dönen token'ı sağ üstten 'Authorize' ile girin."))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH))
                .components(new Components()
                        .addSecuritySchemes(BEARER_AUTH,
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Login'den dönen token'ı yapıştırın (Bearer önekini eklemenize gerek yok).")));
    }
}
