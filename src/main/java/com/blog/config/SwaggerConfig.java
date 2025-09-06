package com.blog.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class SwaggerConfig {

	@Bean
	OpenAPI customOpenApi() {
		final String securityShemaName = "JWT";

		return new OpenAPI()
				.info(new Info().title("Blog API").version("v1.0").description("JWT based platform"))
				.addSecurityItem(new SecurityRequirement().addList(securityShemaName))
				.components(new Components().addSecuritySchemes(securityShemaName, new SecurityScheme()
						.name(securityShemaName).type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
	}
}
