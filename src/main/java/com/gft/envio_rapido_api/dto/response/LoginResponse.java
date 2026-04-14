package com.gft.envio_rapido_api.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO utilizado como resposta da autorização com o token autenticado gerado do usuário")
public record LoginResponse (
        String accessToken
) {
}
