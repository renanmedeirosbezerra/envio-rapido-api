package com.gft.envio_rapido_api.integration.shippingQuoteClient;

import com.gft.envio_rapido_api.dto.requests.ShippingRequestDto;
import com.gft.envio_rapido_api.models.Envio;

public interface ShippingIntegration {
    Envio calculateQuote(ShippingRequestDto shippingRequestDto);
}
