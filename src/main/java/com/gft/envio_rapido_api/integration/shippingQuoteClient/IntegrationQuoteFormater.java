package com.gft.envio_rapido_api.integration.shippingQuoteClient;

import com.gft.envio_rapido_api.models.Envio;

import java.math.BigDecimal;

public class IntegrationQuoteFormater {
    public static Envio toEnvioQuoted(ClientShippingResponse pac, ClientShippingResponse sedex) {
        return Envio.builder()
                .valorPAC(new BigDecimal(getValue(pac)))
                .prazoPAC(Integer.valueOf(getTime(pac)))
                .valorSEDEX(new BigDecimal(getValue(sedex)))
                .prazoSEDEX(Integer.valueOf(getTime(sedex)))
                .build();
    }

    private static String getValue(ClientShippingResponse valorResponse) {
        return valorResponse != null && valorResponse.price() != null ? valorResponse.price().toString() : "0";
    }

    private static String getTime(ClientShippingResponse prazoResponse) {
        return prazoResponse != null && prazoResponse.delivery_time() != null ? prazoResponse.delivery_time().toString() : "0";
    }
}