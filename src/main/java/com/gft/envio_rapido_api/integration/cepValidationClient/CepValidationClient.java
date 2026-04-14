package com.gft.envio_rapido_api.integration.cepValidationClient;

import com.gft.envio_rapido_api.dto.requests.ShippingRequestDto;
import com.gft.envio_rapido_api.exceptions.ExternalCLientIntegrationException;
import com.gft.envio_rapido_api.exceptions.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class CepValidationClient implements CepValidationIntegration{
    private final RestTemplate restTemplate = new RestTemplate();
    @Value("${cepValidation.client.url}")
    private String cepValidationUrl;

    @Override
    public void isCepValid(ShippingRequestDto shippingRequestDto) {
        String cepOrigem = shippingRequestDto.cepOrigem();
        String cepDestino = shippingRequestDto.cepDestino();
        try {
            ClientCepResponse resultCepOrigem = restTemplate.getForObject(
                    String.format(cepValidationUrl, cepOrigem), ClientCepResponse.class);

            ClientCepResponse resultCepDestino = restTemplate.getForObject(
                    String.format(cepValidationUrl, cepDestino), ClientCepResponse.class);

            validateCepResult(resultCepOrigem, cepOrigem);
            validateCepResult(resultCepDestino, cepDestino);

        } catch (ResourceNotFoundException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ExternalCLientIntegrationException("Erro ao consultar API externa de validação de CEP");
        }
    }

    private void validateCepResult(ClientCepResponse cepResult, String cep) {
        if (cepResult == null || Boolean.TRUE.equals(cepResult.erro())) {
            throw new ResourceNotFoundException("CEP inválido: " + cep);
        }
    }
}
