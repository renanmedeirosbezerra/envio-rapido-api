package com.gft.envio_rapido_api.dto.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "DTO utilizado para autenticação do usuário")
public record LoginRequestDto(
        @Schema(description = "Email do usuário cadastrado no banco de dados", example = "user@exemplo.com")
        @NotBlank(message = "Email do usuário é obrigatório")
        @Email(message = "Email inválido")
        String email,

        @Schema(description = "Senha do usuário cadastrado no banco de dados, mínimo de 6 caracteres", example = "senha123")
        @NotBlank(message = "Senha do usuário é obrigatória")
        @Size(min = 6, message = "A senha deve ter no mínimo 6 caracteres")
        String password
) { }
