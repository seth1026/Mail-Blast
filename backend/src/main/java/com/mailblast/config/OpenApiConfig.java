package com.mailblast.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger UI configuration.
 *
 * Dev only (swagger-ui disabled in prod profile).
 *
 * Access at: http://localhost:8080/swagger-ui.html
 * JSON spec:  http://localhost:8080/api-docs
 */
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "Bearer Authentication";

    @Bean
    public OpenAPI mailBlastOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Mail-Blast API")
                .description("""
                    **Mail-Blast** is a production-grade SaaS email outreach platform.
                    
                    ## Authentication
                    Most endpoints require a JWT Bearer token. To get a token:
                    1. `GET /api/v1/auth/google` — initiate Google OAuth2 login
                    2. Receive `accessToken` in response
                    3. Click **Authorize** above and enter: `Bearer <your-token>`
                    """)
                .version("v1.0.0")
                .contact(new Contact()
                    .name("Mail-Blast")
                    .url("https://github.com/your-username/mail-blast"))
                .license(new License()
                    .name("MIT License")
                    .url("https://opensource.org/licenses/MIT")))
            .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
            .components(new Components()
                .addSecuritySchemes(SECURITY_SCHEME_NAME,
                    new SecurityScheme()
                        .name(SECURITY_SCHEME_NAME)
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("Enter your JWT access token")));
    }
}
