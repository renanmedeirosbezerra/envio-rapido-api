package com.gft.envio_rapido_api.mappers;

import com.gft.envio_rapido_api.dto.requests.ShippingRequestDto;
import com.gft.envio_rapido_api.dto.response.FindQuoteResponseDto;
import com.gft.envio_rapido_api.dto.response.ShippingResponseDto;
import com.gft.envio_rapido_api.models.Envio;
import com.gft.envio_rapido_api.models.User;

public class EnvioMapper {
    public static ShippingResponseDto toDto(Envio envio) {
        return ShippingResponseDto.builder()
                .nomeRemetente(envio.getNomeRemetente())
                .cepOrigem(envio.getCepOrigem())
                .cepDestino(envio.getCepDestino())
                .frete(ShippingResponseDto.Frete.builder()
                        .valorPAC(envio.getValorPAC().toString())
                        .prazoPAC(envio.getPrazoPAC().toString())
                        .valorSEDEX(envio.getValorSEDEX().toString())
                        .prazoSEDEX(envio.getPrazoSEDEX().toString())
                        .build())
                .mensagem(formatMessageResponse(envio))
                .build();
    }

    public static FindQuoteResponseDto toDtoWithId(Envio envio) {
        return FindQuoteResponseDto.builder()
                .id(envio.getId().toString())
                .nomeRemetente(envio.getNomeRemetente())
                .cepOrigem(envio.getCepOrigem())
                .cepDestino(envio.getCepDestino())
                .frete(ShippingResponseDto.Frete.builder()
                        .valorPAC(envio.getValorPAC().toString())
                        .prazoPAC(envio.getPrazoPAC().toString())
                        .valorSEDEX(envio.getValorSEDEX().toString())
                        .prazoSEDEX(envio.getPrazoSEDEX().toString())
                        .build())
                .mensagem(formatMessageResponse(envio))
                .build();
    }

    public static Envio toEntity(ShippingRequestDto shippingRequestDto, User user, Envio envio){
        envio.setUser(user);
        envio.setNomeRemetente(shippingRequestDto.nomeRemetente());
        envio.setEndereco(shippingRequestDto.endereco());
        envio.setCepOrigem(shippingRequestDto.cepOrigem());
        envio.setCepDestino(shippingRequestDto.cepDestino());
        envio.setAlturaCaixa(shippingRequestDto.alturaCaixa());
        envio.setComprimentoCaixa(shippingRequestDto.comprimentoCaixa());
        envio.setLarguraCaixa(shippingRequestDto.larguraCaixa());
        envio.setPeso(shippingRequestDto.pesoCaixa());
        return envio;
    }

    public static Envio toEntity(ShippingRequestDto shippingRequestDto, Envio envioQuoted, Envio envio){
        envio.setNomeRemetente(shippingRequestDto.nomeRemetente());
        envio.setEndereco(shippingRequestDto.endereco());
        envio.setCepOrigem(shippingRequestDto.cepOrigem());
        envio.setCepDestino(shippingRequestDto.cepDestino());
        envio.setAlturaCaixa(shippingRequestDto.alturaCaixa());
        envio.setComprimentoCaixa(shippingRequestDto.comprimentoCaixa());
        envio.setLarguraCaixa(shippingRequestDto.larguraCaixa());
        envio.setPeso(shippingRequestDto.pesoCaixa());
        envio.setPrazoPAC(envioQuoted.getPrazoPAC());
        envio.setValorPAC(envioQuoted.getValorPAC());
        envio.setPrazoSEDEX(envioQuoted.getPrazoSEDEX());
        envio.setValorSEDEX(envioQuoted.getValorSEDEX());
        return envio;
    }

    private static String formatMessageResponse(Envio envio){
        String prazoPAC = envio.getPrazoPAC().toString();
        String prazoSEDEX = envio.getPrazoSEDEX().toString();

        if("0".equals(prazoPAC) && "0".equals(prazoSEDEX)) return "Endereço fora da área de cobertura";
        if("0".equals(prazoPAC)) return "Cálculo de frete realizado pelo SEDEX. Fora da área de cobertura pelo PAC";
        if("0".equals(prazoSEDEX)) return "Cálculo de frete realizado pelo PAC. Fora da área de cobertura pelo SEDEX";

        return "Cálculo de frete realizado com sucesso";
    }
}
