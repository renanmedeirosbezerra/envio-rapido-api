package com.gft.envio_rapido_api.integration.shippingQuoteClient;

import com.gft.envio_rapido_api.dto.requests.ShippingRequestDto;
import com.gft.envio_rapido_api.exceptions.ExternalCLientIntegrationException;
import com.gft.envio_rapido_api.exceptions.ResourceNotFoundException;
import com.gft.envio_rapido_api.models.Envio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.*;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShippingClientTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private ShippingClient shippingClient;

    private ShippingRequestDto shippingRequestDto;
    private ClientShippingResponse pac;
    private ClientShippingResponse sedex;
    private String token;
    private String url;

    @BeforeEach
    void setUp() {
        token = "test-token-123";
        url = "https://www.melhorenvio.com.br/api/v2/me/shipment/calculate";

        ReflectionTestUtils.setField(shippingClient, "token", token);
        ReflectionTestUtils.setField(shippingClient, "url", url);

        shippingRequestDto = ShippingRequestDto.builder()
                .cepOrigem("12312312")
                .cepDestino("45645645")
                .alturaCaixa(10)
                .larguraCaixa(20)
                .comprimentoCaixa(30)
                .pesoCaixa(5.25)
                .build();

        pac = ClientShippingResponse.builder()
                .id(1L)
                .name("PAC")
                .price(new BigDecimal("25.50"))
                .delivery_time(5)
                .build();

        sedex = ClientShippingResponse.builder()
                .id(2L)
                .name("SEDEX")
                .price(new BigDecimal("45.00"))
                .delivery_time(2)
                .build();
    }

    @Test
    @DisplayName("Deve calcular cotação com PAC e SEDEX disponíveis")
    void shouldCalculateQuoteWithPacAndSedexAvailable() {
        // Arrange
        ClientShippingResponse[] responseArray = {pac, sedex};
        ResponseEntity<ClientShippingResponse[]> responseEntity = new ResponseEntity<>(responseArray, HttpStatus.OK);
        when(restTemplate.exchange(
                eq(url),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(ClientShippingResponse[].class)
        )).thenReturn(responseEntity);

        // Act
        Envio result = shippingClient.calculateQuote(shippingRequestDto);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getValorPAC()).isEqualTo(new BigDecimal("25.50"));
        assertThat(result.getPrazoPAC()).isEqualTo(5);
        assertThat(result.getValorSEDEX()).isEqualTo(new BigDecimal("45.00"));
        assertThat(result.getPrazoSEDEX()).isEqualTo(2);
        verify(restTemplate).exchange(
                eq(url),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(ClientShippingResponse[].class)
        );
    }

    @Test
    @DisplayName("Deve calcular cotação quando apenas PAC está disponível")
    void shouldCalculateQuoteWhenOnlyPacAvailable() {
        // Arrange
        ClientShippingResponse[] responseArray = {pac};
        ResponseEntity<ClientShippingResponse[]> responseEntity = new ResponseEntity<>(responseArray, HttpStatus.OK);
        when(restTemplate.exchange(
                eq(url),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(ClientShippingResponse[].class)
        )).thenReturn(responseEntity);

        // Act
        Envio result = shippingClient.calculateQuote(shippingRequestDto);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getValorPAC()).isEqualByComparingTo(new BigDecimal("25.50"));
        assertThat(result.getPrazoPAC()).isEqualTo(5);
        assertThat(result.getValorSEDEX()).isEqualByComparingTo(new BigDecimal("0"));
        assertThat(result.getPrazoSEDEX()).isEqualTo(0);
    }

    @Test
    @DisplayName("Deve calcular cotação quando apenas SEDEX está disponível")
    void shouldCalculateQuoteWhenOnlySedexAvailable() {
        // Arrange
        ClientShippingResponse[] responseArray = {sedex};
        ResponseEntity<ClientShippingResponse[]> responseEntity = new ResponseEntity<>(responseArray, HttpStatus.OK);
        when(restTemplate.exchange(
                eq(url),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(ClientShippingResponse[].class)
        )).thenReturn(responseEntity);

        // Act
        Envio result = shippingClient.calculateQuote(shippingRequestDto);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getValorPAC()).isEqualByComparingTo(new BigDecimal("0"));
        assertThat(result.getPrazoPAC()).isEqualTo(0);
        assertThat(result.getValorSEDEX()).isEqualByComparingTo(new BigDecimal("45.00"));
        assertThat(result.getPrazoSEDEX()).isEqualTo(2);
    }

    @Test
    @DisplayName("Deve lançar exceção quando resposta da API for vazia")
    void shouldThrowExceptionWhenApiResponseIsEmpty() {
        // Arrange
        ResponseEntity<ClientShippingResponse[]> responseEntity = new ResponseEntity<>(null, HttpStatus.OK);
        when(restTemplate.exchange(
                eq(url),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(ClientShippingResponse[].class)
        )).thenReturn(responseEntity);

        // Act & Assert
        assertThatThrownBy(() -> shippingClient.calculateQuote(shippingRequestDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Resposta da API externa de cotação de frete vazia");
    }

    @Test
    @DisplayName("Deve lançar exceção quando API externa falhar")
    void shouldThrowExceptionWhenExternalApiFails() {
        // Arrange
        when(restTemplate.exchange(
                eq(url),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(ClientShippingResponse[].class)
        )).thenThrow(new HttpClientErrorException(HttpStatus.BAD_REQUEST));

        // Act & Assert
        assertThatThrownBy(() -> shippingClient.calculateQuote(shippingRequestDto))
                .isInstanceOf(ExternalCLientIntegrationException.class)
                .hasMessageContaining("Erro ao consultar API externa de cotação de frete");
    }

    @Test
    @DisplayName("Deve montar os headers corretamente")
    void shouldConfigureHeadersCorrectly() {
        // Arrange
        ClientShippingResponse[] responseArray = {pac};
        ResponseEntity<ClientShippingResponse[]> responseEntity = new ResponseEntity<>(responseArray, HttpStatus.OK);
        ArgumentCaptor<HttpEntity> entityCaptor = ArgumentCaptor.forClass(HttpEntity.class);
        when(restTemplate.exchange(
                eq(url),
                eq(HttpMethod.POST),
                entityCaptor.capture(),
                eq(ClientShippingResponse[].class)
        )).thenReturn(responseEntity);

        // Act
        shippingClient.calculateQuote(shippingRequestDto);

        // Assert
        HttpEntity capturedEntity = entityCaptor.getValue();
        HttpHeaders headers = capturedEntity.getHeaders();
        assertThat(headers.getContentType()).isEqualTo(MediaType.APPLICATION_JSON);
        assertThat(headers.getAccept()).contains(MediaType.APPLICATION_JSON);
        assertThat(headers.getFirst(HttpHeaders.AUTHORIZATION)).isEqualTo("Bearer " + token);
    }

    @Test
    @DisplayName("Deve montar corpo da requisição corretamente")
    void shouldBuildRequestBodyCorrectly() {
        // Arrange
        ClientShippingResponse[] responseArray = {pac};
        ResponseEntity<ClientShippingResponse[]> responseEntity = new ResponseEntity<>(responseArray, HttpStatus.OK);
        ArgumentCaptor<HttpEntity> entityCaptor = ArgumentCaptor.forClass(HttpEntity.class);
        when(restTemplate.exchange(
                eq(url),
                eq(HttpMethod.POST),
                entityCaptor.capture(),
                eq(ClientShippingResponse[].class)
        )).thenReturn(responseEntity);

        // Act
        shippingClient.calculateQuote(shippingRequestDto);

        // Assert
        HttpEntity<ClientShippingRequest> capturedEntity = entityCaptor.getValue();
        ClientShippingRequest body = capturedEntity.getBody();
        assertThat(body).isNotNull();
        assertThat(body.from().postal_code()).isEqualTo("12312312");
        assertThat(body.to().postal_code()).isEqualTo("45645645");
        assertThat(body.pack().height()).isEqualTo(10);
        assertThat(body.pack().width()).isEqualTo(20);
        assertThat(body.pack().length()).isEqualTo(30);
        assertThat(body.pack().weight()).isEqualTo(5.25);
    }
}