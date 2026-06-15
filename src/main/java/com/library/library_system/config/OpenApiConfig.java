package com.library.library_system.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Konfiguracja Swagger / OpenAPI dla dokumentacji API.
 *
 * <p><b>Co robi:</b>
 * <ul>
 *   <li>Tworzy stronę tytułową dokumentacji (tytuł, wersja, opis).</li>
 *   <li>Definiuje schemat bezpieczeństwa JWT (Bearer Token) —
 *       dzięki temu w Swagger UI pojawia się przycisk "Authorize",
 *       gdzie można wkleić token JWT, a Swagger będzie go automatycznie
 *       dodawał do nagłówka {@code Authorization} każdego requestu.</li>
 *   <li>Ustawia JWT jako wymaganie GLOBALNE — każdy endpoint
 *       pokazuje kłódkę w Swagger UI (nawet publiczne GETy —
 *       to tylko informacja wizualna, nie wpływa na działanie Spring Security).</li>
 * </ul>
 *
 * <p><b>Dostęp:</b>
 * <ul>
 *   <li>Swagger UI: <a href="http://localhost:8080/swagger-ui.html">/swagger-ui.html</a></li>
 *   <li>OpenAPI JSON: <a href="http://localhost:8080/v3/api-docs">/v3/api-docs</a></li>
 * </ul>
 *
 * <p><b>Jak używać tokena w Swaggerze:</b>
 * <ol>
 *   <li>Wywołaj POST /api/auth/login — dostaniesz token JWT.</li>
 *   <li>Kliknij zielony przycisk "Authorize" na górze strony.</li>
 *   <li>Wklej: {@code Bearer <twój_token>} (np. {@code Bearer eyJhbGci...}).</li>
 *   <li>Od teraz wszystkie requesty z Swaggera będą miały nagłówek Authorization.</li>
 * </ol>
 *
 * @see <a href="https://springdoc.org">springdoc-openapi</a>
 */
@Configuration
public class OpenApiConfig {

    /**
     * Tworzy konfigurację OpenAPI z nazwą, wersją i schematem JWT.
     */
    @Bean
    public OpenAPI customOpenAPI() {
        // Nazwa schematu — używana w przycisku Authorize i przy każdej operacji
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                // Metadane widoczne na górze strony Swaggera
                .info(new Info()
                        .title("Library Management System API")
                        .version("1.0")
                        .description("Dokumentacja API systemu bibliotecznego z zabezpieczeniem JWT."))

                // Dodajemy JWT jako globalne wymaganie (kłódka przy każdym endpoincie)
                .addSecurityItem(new SecurityRequirement()
                        .addList(securitySchemeName))

                // Definicja schematu: Bearer Token w nagłówku Authorization
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName, new SecurityScheme()
                                .name(securitySchemeName)     // nazwa wyświetlana w UI
                                .type(SecurityScheme.Type.HTTP) // typ: HTTP authentication
                                .scheme("bearer")             // schemat: Bearer
                                .bearerFormat("JWT")));       // format tokena: JWT
    }
}