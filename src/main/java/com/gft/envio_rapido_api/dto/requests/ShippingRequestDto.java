package com.gft.envio_rapido_api.dto.requests;

import com.gft.envio_rapido_api.utils.Cep;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Schema(description = "DTO usado para entrada dos dados e dimensões necessários para cálculo do frete")
@Builder
public record ShippingRequestDto(

        @NotBlank(message = "Nome do remetente é obrigatório")
        String nomeRemetente,

        @NotBlank(message = "Endereço de entrega é obrigatório")
        String endereco,

        @Schema(description = "CEP de origem do usuário com validação de entrada", example = "12.345-678")
        @Cep
        String cepOrigem,

        @Schema(description = "CEP de destino do usuário com validação de entrada", example = "12345678")
        @Cep
        String cepDestino,

        @Schema(description = "Altura da caixa em centímetros", example = "20")
        @NotNull(message = "A altura da caixa é obrigatória")
        @DecimalMin(value = "1", message = "A altura deve ser no mínimo 1 cm")
        @DecimalMax(value = "70", message = "A altura deve ser no máximo 70 cm")
        double alturaCaixa,

        @Schema(description = "Largura da caixa em centímetros", example = "30")
        @NotNull(message = "A largura da caixa é obrigatória")
        @DecimalMin(value = "10", message = "A largura deve ser no mínimo 10 cm")
        @DecimalMax(value = "70", message = "A largura deve ser no máximo 70 cm")
        double larguraCaixa,

        @Schema(description = "Comprimento da caixa em centímetros", example = "40")
        @NotNull(message = "O comprimento da caixa é obrigatório")
        @DecimalMin(value = "15", message = "O comprimento deve ser no mínimo 15 cm")
        @DecimalMax(value = "70", message = "O comprimento deve ser no máximo 70 cm")
        double comprimentoCaixa,

        @Schema(description = "Peso da caixa em quilogramas", example = "2.5")
        @NotNull(message = "O peso da caixa é obrigatório")
        @DecimalMin(value = "0.3", message = "O peso deve ser no mínimo 0.3 kg")
        @DecimalMax(value = "30", message = "O peso deve ser no máximo 30 kg")
        double pesoCaixa
) {

    public ShippingRequestDto {
        cepOrigem = formatCep(cepOrigem);
        cepDestino = formatCep(cepDestino);
    }

    private static String formatCep(String cep) {
        return cep == null ? null : cep.replaceAll("\\D", "");
    }
}