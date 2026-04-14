package com.gft.envio_rapido_api.dto.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Schema(description = "DTO usado para criação e atualização de usuários")
@Builder
public record UserRequestDto (
        @Schema(description = "Nome completo do usuário", example = "João da Silva")
        @NotBlank(message = "Nome do usuário é obrigatório")
        String name,

        @Schema(description = "Email do usuário com validação de formato", example = "user@example.com")
        @NotBlank(message = "Email do usuário é obrigatório")
        @Email(message = "Email inválido")
        String email,

        @Schema(description = "Senha do usuário com validação de no mínimo 6 caracteres", example = "senha123")
        @NotBlank(message = "Senha do usuário é obrigatória")
        @Size(min = 6, message = "A senha deve ter no mínimo 6 caracteres")
        String password,

        @Schema(description = "Telefone do usuário com filtro para validação do formato", example = "(15) 98765-4321")
        @NotBlank(message = "Telefone do usuário é obrigatório")
        @Pattern(regexp = "^\\(?\\d{2}\\)?\\s?(?:9\\d{4}|\\d{4})-?\\d{4}$", message = "Telefone inválido")
        String phone
) {}
