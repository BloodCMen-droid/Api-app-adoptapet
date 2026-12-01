package com.adoptapet.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Swagger UI en /swagger-ui.html. */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI adoptaPetOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("AdoptaPet API")
                        .version("1.0")
                        .description("Backend de AdoptaPet: catálogo de mascotas, favoritos, "
                                + "solicitudes de adopción y refugio. Sin autenticación en el backend: "
                                + "el usuario se identifica con el encabezado X-Firebase-Uid."));
    }
}
