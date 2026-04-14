package com.gft.envio_rapido_api.integration.cepValidationClient;

import com.gft.envio_rapido_api.dto.requests.ShippingRequestDto;
import com.gft.envio_rapido_api.exceptions.ExternalCLientIntegrationException;
import com.gft.envio_rapido_api.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CepValidationClientTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private CepValidationClient cepValidationClient;

    private ShippingRequestDto shippingRequestDto;
    private ClientCepResponse cepOrigemResult;
    private ClientCepResponse cepDestinoResult;
    private String cepValidationUrl;

    @BeforeEach
    void setUp() {
        // Simula a propriedade @Value
        cepValidationUrl = "https://viacep.com.br/ws/%s/json/";
        ReflectionTestUtils.setField(cepValidationClient, "cepValidationUrl", cepValidationUrl);
        ReflectionTestUtils.setField(cepValidationClient, "restTemplate", restTemplate);

        shippingRequestDto = ShippingRequestDto.builder()
                .cepOrigem("12312312")
                .cepDestino("99999999")
                .alturaCaixa(10.0)
                .larguraCaixa(15.0)
                .comprimentoCaixa(20.0)
                .pesoCaixa(1.5)
                .build();

        cepOrigemResult = new ClientCepResponse(
                "12312312", "Avenida Exemplo", "", "Jardim Exemplo",
                "São Paulo", "SP", "1234567", "", "11", "", false
        );
        cepDestinoResult = new ClientCepResponse(
                "99999999", "Rua Exemplo", "", "Parque Exemplo",
                "São Paulo", "SP", "1234567", "", "11", "", false
        );
    }

    @Test
    @DisplayName("Deve validar CEPs válidos com sucesso")
    void shouldValidateValidCepsSuccessfully() {
        // Arrange
        when(restTemplate.getForObject(String.format(cepValidationUrl, "12312312"), ClientCepResponse.class))
                .thenReturn(cepOrigemResult);
        when(restTemplate.getForObject(String.format(cepValidationUrl, "99999999"), ClientCepResponse.class))
                .thenReturn(cepDestinoResult);

        // Act & Assert
        assertThatCode(() -> cepValidationClient.isCepValid(shippingRequestDto))
                .doesNotThrowAnyException();
        verify(restTemplate, times(2)).getForObject(anyString(), eq(ClientCepResponse.class));
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException quando CEP de origem for inválido")
    void shouldThrowExceptionWhenOriginCepIsInvalid() {
        // Arrange
        ClientCepResponse invalidCepResult = new ClientCepResponse(
                null, null, null, null, null,
                null, null, null, null, null, true
        );
        when(restTemplate.getForObject(String.format(cepValidationUrl, "12312312"), ClientCepResponse.class))
                .thenReturn(invalidCepResult);

        // Act & Assert
        assertThatThrownBy(() -> cepValidationClient.isCepValid(shippingRequestDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("CEP inválido: 12312312");
        verify(restTemplate).getForObject(String.format(cepValidationUrl, "12312312"), ClientCepResponse.class);
    }

    @Test
    @DisplayName("Deve lançar exceção quando CEP de destino for inválido")
    void shouldThrowExceptionWhenDestinationCepIsInvalid() {
        // Arrange
        ClientCepResponse invalidCepResult = new ClientCepResponse(
                null, null, null, null,
                null, null, null, null, null, null, true
        );
        when(restTemplate.getForObject(String.format(cepValidationUrl, "12312312"), ClientCepResponse.class))
                .thenReturn(cepOrigemResult);
        when(restTemplate.getForObject(String.format(cepValidationUrl, "99999999"), ClientCepResponse.class))
                .thenReturn(invalidCepResult);

        // Act & Assert
        assertThatThrownBy(() -> cepValidationClient.isCepValid(shippingRequestDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("CEP inválido: 99999999");
        verify(restTemplate, times(2)).getForObject(anyString(), eq(ClientCepResponse.class));
    }

    @Test
    @DisplayName("Deve lançar exceção de integração quando API externa falhar")
    void shouldThrowIntegrationExceptionWhenExternalApiFails() {
        // Arrange
        when(restTemplate.getForObject(cepValidationUrl, ClientCepResponse.class))
                .thenThrow(new HttpClientErrorException(org.springframework.http.HttpStatus.BAD_REQUEST));

        // Act & Assert
        assertThatThrownBy(() -> cepValidationClient.isCepValid(shippingRequestDto))
                .isInstanceOf(ExternalCLientIntegrationException.class)
                .hasMessageContaining("Erro ao consultar API externa de validação de CEP");
        verify(restTemplate).getForObject(anyString(), eq(ClientCepResponse.class));
    }
}