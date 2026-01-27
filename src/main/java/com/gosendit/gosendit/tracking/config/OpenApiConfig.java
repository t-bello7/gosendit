package com.gosendit.gosendit.tracking.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Rider Tracking Service",
                version = "v1",
                description = "API documentation for the rider tracking service."
        )
)
public class OpenApiConfig {
}
