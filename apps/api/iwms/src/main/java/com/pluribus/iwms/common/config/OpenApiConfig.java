package com.pluribus.iwms.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI iwmsOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("IWMS API")
                        .description("Internship Workflow Management System API documentation")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("Pluribus"))
                        .license(new License()
                                .name("Internal Academic Project")));
    }
}