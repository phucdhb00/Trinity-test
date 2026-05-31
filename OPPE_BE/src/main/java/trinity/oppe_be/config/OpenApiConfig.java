package trinity.oppe_be.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Order Pricing & Promotion Engine API")
                        .version("1.0.0")
                        .description("REST API for calculating order prices with configurable promotion rules")
                        .contact(new Contact().name("Trinity").email("dev@trinity.com"))
                );
    }
}
