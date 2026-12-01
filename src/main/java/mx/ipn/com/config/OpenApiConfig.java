package mx.ipn.com.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI schoolEventsOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("School Events & Badges API")
                        .version("1.0.0")
                        .description("API para la gestión de eventos estudiantiles: inscripciones, "
                                + "bitácora de asistencia y evidencias, y gamificación mediante insignias."));
    }
}
