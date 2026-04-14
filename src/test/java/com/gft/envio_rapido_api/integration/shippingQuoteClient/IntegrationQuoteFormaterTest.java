package com.gft.envio_rapido_api.integration.shippingQuoteClient;

import com.gft.envio_rapido_api.models.Envio;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

class IntegrationQuoteFormaterTest {

    @Test
    @DisplayName("Deve formatar resposta com PAC e SEDEX válidos")
    void shouldFormatResponseWithValidPacAndSedex() {
        // Arrange
        ClientShippingResponse pac = ClientShippingResponse.builder()
                .name("PAC")
                .price(new BigDecimal("25.50"))
                .delivery_time(5)
                .build();

        ClientShippingResponse sedex = ClientShippingResponse.builder()
                .name("SEDEX")
                .price(new BigDecimal("45.00"))
                .delivery_time(2)
                .build();

        // Act
        Envio result = IntegrationQuoteFormater.toEnvioQuoted(pac, sedex);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getValorPAC()).isEqualByComparingTo(new BigDecimal("25.50"));
        assertThat(result.getPrazoPAC()).isEqualTo(5);
        assertThat(result.getValorSEDEX()).isEqualByComparingTo(new BigDecimal("45.00"));
        assertThat(result.getPrazoSEDEX()).isEqualTo(2);
    }

    @Test
    @DisplayName("Deve retornar valores zero quando PAC for nulo")
    void shouldReturnZeroValuesWhenPacIsNull() {
        // Arrange
        ClientShippingResponse sedex = ClientShippingResponse.builder()
                .name("SEDEX")
                .price(new BigDecimal("45.00"))
                .delivery_time(2)
                .build();

        // Act
        Envio result = IntegrationQuoteFormater.toEnvioQuoted(null, sedex);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getValorPAC()).isEqualByComparingTo(new BigDecimal("0"));
        assertThat(result.getPrazoPAC()).isEqualTo(0);
        assertThat(result.getValorSEDEX()).isEqualByComparingTo(new BigDecimal("45.00"));
        assertThat(result.getPrazoSEDEX()).isEqualTo(2);
    }

    @Test
    @DisplayName("Deve retornar valores zero quando SEDEX for nulo")
    void shouldReturnZeroValuesWhenSedexIsNull() {
        // Arrange
        ClientShippingResponse pac = ClientShippingResponse.builder()
                .name("PAC")
                .price(new BigDecimal("25.50"))
                .delivery_time(5)
                .build();

        // Act
        Envio result = IntegrationQuoteFormater.toEnvioQuoted(pac, null);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getValorPAC()).isEqualByComparingTo(new BigDecimal("25.50"));
        assertThat(result.getPrazoPAC()).isEqualTo(5);
        assertThat(result.getValorSEDEX()).isEqualByComparingTo(new BigDecimal("0"));
        assertThat(result.getPrazoSEDEX()).isEqualTo(0);
    }

    @Test
    @DisplayName("Deve retornar todos valores zero quando ambos forem nulos")
    void shouldReturnAllZeroValuesWhenBothAreNull() {
        // Act
        Envio result = IntegrationQuoteFormater.toEnvioQuoted(null, null);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getValorPAC()).isEqualByComparingTo(new BigDecimal("0"));
        assertThat(result.getPrazoPAC()).isEqualTo(0);
        assertThat(result.getValorSEDEX()).isEqualByComparingTo(new BigDecimal("0"));
        assertThat(result.getPrazoSEDEX()).isEqualTo(0);
    }

    @Test
    @DisplayName("Deve retornar valor zero quando price do PAC for nulo")
    void shouldReturnZeroValueWhenPacPriceIsNull() {
        // Arrange
        ClientShippingResponse pac = ClientShippingResponse.builder()
                .name("PAC")
                .price(null)
                .delivery_time(5)
                .build();

        ClientShippingResponse sedex = ClientShippingResponse.builder()
                .name("SEDEX")
                .price(new BigDecimal("45.00"))
                .delivery_time(2)
                .build();

        // Act
        Envio result = IntegrationQuoteFormater.toEnvioQuoted(pac, sedex);

        // Assert
        assertThat(result.getValorPAC()).isEqualByComparingTo(new BigDecimal("0"));
        assertThat(result.getValorSEDEX()).isEqualByComparingTo(new BigDecimal("45.00"));
    }

    @Test
    @DisplayName("Deve retornar prazo zero quando delivery_time do SEDEX for nulo")
    void shouldReturnZeroDeadlineWhenSedexDeliveryTimeIsNull() {
        // Arrange
        ClientShippingResponse pac = ClientShippingResponse.builder()
                .name("PAC")
                .price(new BigDecimal("25.50"))
                .delivery_time(5)
                .build();

        ClientShippingResponse sedex = ClientShippingResponse.builder()
                .name("SEDEX")
                .price(new BigDecimal("45.00"))
                .delivery_time(null)
                .build();

        // Act
        Envio result = IntegrationQuoteFormater.toEnvioQuoted(pac, sedex);

        // Assert
        assertThat(result.getPrazoPAC()).isEqualTo(5);
        assertThat(result.getPrazoSEDEX()).isEqualTo(0);
    }
}