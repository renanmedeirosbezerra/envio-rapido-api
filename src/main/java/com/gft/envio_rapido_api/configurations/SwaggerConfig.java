package com.gft.envio_rapido_api.configurations;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

@OpenAPIDefinition(
        info = @Info( title = "Envio Rápido API",
                description = "API para cotação de fretes e gestão de usuários com autenticação JWT."),
        security = {@SecurityRequirement( name = "bearerAuth")}
)
@SecurityScheme(
        name = "bearerAuth",
        description = "JWT autorização a partir do email e senha pela rota /login.",
        scheme = "bearer",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        in = SecuritySchemeIn.HEADER
)
public class SwaggerConfig {

}
