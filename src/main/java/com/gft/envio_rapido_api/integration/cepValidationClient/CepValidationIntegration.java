package com.gft.envio_rapido_api.integration.cepValidationClient;

import com.gft.envio_rapido_api.dto.requests.ShippingRequestDto;

public interface CepValidationIntegration {
    void isCepValid(ShippingRequestDto shippingRequestDto);
}
