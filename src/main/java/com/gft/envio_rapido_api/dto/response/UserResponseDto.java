package com.gft.envio_rapido_api.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "DTO utilizado para resposta da criação, atualização e busca de usuários")
public record UserResponseDto (
    String id,
    String name,
    String email,
    String phone,
    String role){
}