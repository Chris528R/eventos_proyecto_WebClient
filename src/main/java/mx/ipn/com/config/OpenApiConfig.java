package mx.ipn.com.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;

/**
 * Swagger UI con boton "Authorize": pegar el token de POST /api/v1/auth/login
 * (sin el prefijo "Bearer") y se envia en todas las peticiones.
 */
@Configuration
@SecurityScheme(
        name = OpenApiConfig.BEARER,
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Token JWT obtenido en POST /api/v1/auth/login o /api/v1/auth/registro")
public class OpenApiConfig {

    public static final String BEARER = "bearerAuth";

    @Bean
    public OpenAPI schoolEventsOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("School Events & Badges API")
                        .version("1.0.0")
                        .description("API para la gestión de eventos estudiantiles: inscripciones, "
                                + "bitácora de asistencia y evidencias, y gamificación mediante insignias."))
                .addSecurityItem(new SecurityRequirement().addList(BEARER));
    }
}
