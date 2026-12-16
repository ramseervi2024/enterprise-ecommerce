package com.rajvastra.ecommerce.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info=@Info(title="RAJVAStra Marketplace API",version="1.0",description="Rajasthan ethnic fashion and artisan marketplace APIs"))
@SecurityScheme(name="basicAuth",type=SecuritySchemeType.HTTP,scheme="basic")
public class OpenApiConfig {}

