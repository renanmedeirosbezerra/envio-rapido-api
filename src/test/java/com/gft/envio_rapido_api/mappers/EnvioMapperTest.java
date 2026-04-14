package com.gft.envio_rapido_api.mappers;

import com.gft.envio_rapido_api.dto.response.ShippingResponseDto;
import com.gft.envio_rapido_api.models.Envio;
import com.gft.envio_rapido_api.models.User;
import com.gft.envio_rapido_api.utils.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class EnvioMapperTest {

    private Envio envio;

    @BeforeEach
    void setUp() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .name("Bruno Oliveira")
                .email("bruno@email.com")
                .password("encodedPassword")
                .phone("11999999999")
                .role(Set.of(Role.ROLE_USER))
                .build();

        envio = Envio.builder()
                .id(UUID.randomUUID())
                .user(user)
                .nomeRemetente("Bruno Oliveira")
                .cepOrigem("12312312")
                .cepDestino("45645645")
                .larguraCaixa(15.0)
                .alturaCaixa(10.0)
                .comprimentoCaixa(20.0)
                .peso(1.5)
                .valorPAC(new BigDecimal("21.35"))
                .prazoPAC(5)
                .valorSEDEX(new BigDecimal("42.13"))
                .prazoSEDEX(2)
                .build();
    }

    @Test
    @DisplayName("Deve retornar mensagem quando apenas PAC está disponível")
    void shouldReturnMessageWhenOnlyPacAvailable() {
        // Arrange
        envio.setPrazoSEDEX(0);

        // Act
        ShippingResponseDto result = EnvioMapper.toDto(envio);

        // Assert
        assertThat(result.mensagem()).isEqualTo("Cálculo de frete realizado pelo PAC. Fora da área de cobertura pelo SEDEX");
    }

    @Test
    @DisplayName("Deve retornar mensagem quando apenas SEDEX está disponível")
    void shouldReturnMessageWhenOnlySedexAvailable() {
        // Arrange
        envio.setPrazoPAC(0);

        // Act
        ShippingResponseDto result = EnvioMapper.toDto(envio);

        // Assert
        assertThat(result.mensagem()).isEqualTo("Cálculo de frete realizado pelo SEDEX. Fora da área de cobertura pelo PAC");
    }

    @Test
    @DisplayName("Deve retornar mensagem quando ambos estão fora da área de cobertura")
    void shouldReturnMessageWhenBothOutOfCoverage() {
        // Arrange
        envio.setPrazoPAC(0);
        envio.setPrazoSEDEX(0);

        // Act
        ShippingResponseDto result = EnvioMapper.toDto(envio);

        // Assert
        assertThat(result.mensagem()).isEqualTo("Endereço fora da área de cobertura");
    }

    @Test
    @DisplayName("Deve retornar mensagem de sucesso quando ambos estão disponíveis")
    void shouldReturnSuccessMessageWhenBothAvailable() {
        // Act
        ShippingResponseDto result = EnvioMapper.toDto(envio);

        // Assert
        assertThat(result.mensagem()).isEqualTo("Cálculo de frete realizado com sucesso");
    }
}