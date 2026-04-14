package com.gft.envio_rapido_api.integration.cepValidationClient;

public record ClientCepResponse(
        String cep,
        String logradouro,
        String complemento,
        String bairro,
        String localidade,
        String uf,
        String ibge,
        String gia,
        String ddd,
        String siafi,
        Boolean erro
) {
}
