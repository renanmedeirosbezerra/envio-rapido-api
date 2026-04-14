package com.gft.envio_rapido_api.dto.errors;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Map;

@Builder
@Schema(description = "DTO utilizado para formatação dos erros de validação dos requests")
public record ValidationErrorDto (
        @Schema(example = "400")
        int status,

        @Schema(example = "VALIDATION_ERROR")
        String error,

        @Schema(example = "Erro de validação nos campos: " )
        String message,

        @Schema(example = "email: Email inválido")
        Map<String, String> errors,

        @Schema(example = "/api/envios")
        String path,

        @Schema(example = "timestamp: 2025-11-10T10:34:08.612Z")
        LocalDateTime timestamp
){}
