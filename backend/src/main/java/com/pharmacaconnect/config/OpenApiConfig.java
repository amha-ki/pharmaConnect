package com.pharmacaconnect.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI pharmaConnectOpenApi() {
        return new OpenAPI().info(new Info()
            .title("PharmaConnect API")
            .version("1.0.0")
            .description("""
                REST API for medicine listing discovery and wholesaler coordination.

                Authentication uses an HTTP session. Use the login operation first;
                the browser stores the session cookie for subsequent requests.
                Administrator, wholesaler, and pharmacy-owner endpoints enforce their
                respective roles. Order requests do not process payments or deliveries.
                Contact details for an order are available after the wholesaler accepts it.
                """)
            .contact(new Contact().name("PharmaConnect")));
    }
}
