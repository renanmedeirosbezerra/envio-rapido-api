package com.gft.envio_rapido_api.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "DTO utilizado para resposta com Id da busca de cotações de fretes")
public record FindQuoteResponseDto(
        String id,
        String nomeRemetente,
        String cepOrigem,
        String cepDestino,
        ShippingResponseDto.Frete frete,
        String mensagem
) {
    @Builder
    public record Frete (
            String valorPAC,
            String prazoPAC,
            String valorSEDEX,
            String prazoSEDEX
    ){}
}
