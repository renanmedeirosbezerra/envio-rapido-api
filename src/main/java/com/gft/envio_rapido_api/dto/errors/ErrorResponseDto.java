package com.gft.envio_rapido_api.dto.errors;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;


@Builder
@Schema(description = "DTO utilizado para formatação das exceptions")
public record ErrorResponseDto (
        @Schema(example = "404")
        int status,

        @Schema(example = "NOT_FOUND")
        String error,

        @Schema(example = "Usuário não encontrado")
        String message,

        @Schema(example = "/api/users")
        String path,

        @Schema(example = "timestamp: 2025-11-10T10:34:08.612Z")
        LocalDateTime timestamp
){}
