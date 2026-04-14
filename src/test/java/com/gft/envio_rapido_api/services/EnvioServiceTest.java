package com.gft.envio_rapido_api.services;

import com.gft.envio_rapido_api.dto.requests.ShippingRequestDto;
import com.gft.envio_rapido_api.dto.response.FindQuoteResponseDto;
import com.gft.envio_rapido_api.dto.response.ShippingResponseDto;
import com.gft.envio_rapido_api.exceptions.ForbiddenAccessException;
import com.gft.envio_rapido_api.exceptions.ResourceNotFoundException;
import com.gft.envio_rapido_api.integration.cepValidationClient.CepValidationIntegration;
import com.gft.envio_rapido_api.integration.shippingQuoteClient.ShippingIntegration;
import com.gft.envio_rapido_api.models.Envio;
import com.gft.envio_rapido_api.models.User;
import com.gft.envio_rapido_api.rabbitmq.RabbitMQProducer;
import com.gft.envio_rapido_api.repositories.EnvioRepository;
import com.gft.envio_rapido_api.repositories.UserRepository;
import com.gft.envio_rapido_api.utils.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnvioServiceTest {

    @Mock
    private ShippingIntegration shippingIntegration;

    @Mock
    private CepValidationIntegration cepValidationIntegration;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EnvioRepository envioRepository;

    @Mock
    private JwtAuthenticationToken token;

    @Mock
    private RabbitMQProducer producer;

    @InjectMocks
    private EnvioService envioService;

    private User user;
    private ShippingRequestDto shippingRequestDto;
    private Envio envioQuoted;
    private Envio envioSaved;
    private UUID userId;
    private UUID envioId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();

        envioId = UUID.randomUUID();

        user = User.builder()
                .id(userId)
                .name("Lucas Costa")
                .email("lucas@email.com")
                .password("encodedPassword")
                .phone("11999999999")
                .role(Set.of(Role.ROLE_USER))
                .envios(new ArrayList<>())
                .build();

        shippingRequestDto = ShippingRequestDto.builder()
                .cepOrigem("12345678")
                .cepDestino("87654321")
                .alturaCaixa(10.0)
                .larguraCaixa(15.0)
                .comprimentoCaixa(20.0)
                .pesoCaixa(1.5)
                .build();

        envioQuoted = Envio.builder()
                .valorPAC(new BigDecimal("25.50"))
                .prazoPAC(5)
                .valorSEDEX(new BigDecimal("45.00"))
                .prazoSEDEX(2)
                .build();

        envioSaved = Envio.builder()
                .id(envioId)
                .user(user)
                .nomeRemetente("Lucas Costa")
                .cepOrigem("12345678")
                .cepDestino("87654321")
                .larguraCaixa(15.0)
                .alturaCaixa(10.0)
                .comprimentoCaixa(20.0)
                .peso(1.5)
                .valorPAC(new BigDecimal("25.50"))
                .prazoPAC(5)
                .valorSEDEX(new BigDecimal("45.00"))
                .prazoSEDEX(2)
                .build();
    }

    @Test
    @DisplayName("Deve calcular cotação de frete com sucesso")
    void shouldCalculateShippingQuoteSuccessfully() {
        // Arrange
        when(token.getName()).thenReturn(userId.toString());
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        doNothing().when(cepValidationIntegration).isCepValid(shippingRequestDto);
        when(shippingIntegration.calculateQuote(shippingRequestDto)).thenReturn(envioQuoted);
        when(envioRepository.save(any(Envio.class))).thenReturn(envioSaved);
        doNothing().when(producer).sendMessage(any(ShippingResponseDto.class));

        // Act
        ShippingResponseDto result = envioService.calculateShippingQuote(token, shippingRequestDto);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.nomeRemetente()).isEqualTo("Lucas Costa");
        assertThat(result.cepOrigem()).isEqualTo("12345678");
        assertThat(result.cepDestino()).isEqualTo("87654321");
        assertThat(result.frete().valorPAC()).isEqualTo("25.50");
        assertThat(result.frete().prazoPAC()).isEqualTo("5");
        assertThat(result.mensagem()).isEqualTo("Cálculo de frete realizado com sucesso");
        verify(userRepository).findById(userId);
        verify(cepValidationIntegration).isCepValid(shippingRequestDto);
        verify(shippingIntegration).calculateQuote(shippingRequestDto);
        verify(envioRepository).save(any(Envio.class));
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException quando usuário não for encontrado ao calcular cotação")
    void shouldThrowExceptionWhenUserNotFoundInCalculateQuote() {
        // Arrange
        when(token.getName()).thenReturn(userId.toString());
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> envioService.calculateShippingQuote(token, shippingRequestDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Usuário não encontrado");
        verify(userRepository).findById(userId);
        verifyNoInteractions(cepValidationIntegration, shippingIntegration, envioRepository);
    }

    @Test
    @DisplayName("Deve retornar resultado mesmo se publicação na fila falhar")
    void shouldReturnResultEvenIfRabbitMQFails() {
        // Arrange
        when(token.getName()).thenReturn(userId.toString());
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        doNothing().when(cepValidationIntegration).isCepValid(shippingRequestDto);
        when(shippingIntegration.calculateQuote(shippingRequestDto)).thenReturn(envioQuoted);
        when(envioRepository.save(any(Envio.class))).thenReturn(envioSaved);
        doThrow(new RuntimeException()).when(producer).sendMessage(any(ShippingResponseDto.class));

        // Act & Assert
        assertThatCode(() -> envioService.calculateShippingQuote(token, shippingRequestDto))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Deve verificar que mensagem é enviada com dados corretos")
    void shouldSendMessageWithCorrectData() {
        // Arrange
        when(token.getName()).thenReturn(userId.toString());
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        doNothing().when(cepValidationIntegration).isCepValid(shippingRequestDto);
        when(shippingIntegration.calculateQuote(shippingRequestDto)).thenReturn(envioQuoted);
        when(envioRepository.save(any(Envio.class))).thenReturn(envioSaved);

        // Act
        ShippingResponseDto result = envioService.calculateShippingQuote(token, shippingRequestDto);

        // Assert
        verify(producer).sendMessage(argThat(dto ->
                dto.nomeRemetente().equals("Lucas Costa") &&
                        dto.cepOrigem().equals("12345678") &&
                        dto.frete().valorPAC().equals("25.50")
        ));
    }


    @Test
    @DisplayName("Deve encontrar cotação pelo Id")
    void shouldFindShippingQuoteById() {
        // Arrange
        when(envioRepository.findById(envioId)).thenReturn(Optional.of(envioSaved));

        // Act
        ShippingResponseDto result = envioService.findShippingQuoteById(envioId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.nomeRemetente()).isEqualTo("Lucas Costa");
        verify(envioRepository).findById(envioId);
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException quando cotação não for encontrada pelo Id")
    void shouldThrowExceptionWhenShippingQuoteNotFound() {
        // Arrange
        when(envioRepository.findById(envioId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> envioService.findShippingQuoteById(envioId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Cotação de frete não encontrada");
    }

    @Test
    @DisplayName("Deve buscar todas as cotações do usuário autenticado")
    void shouldFindAllShippingQuotesByUser() {
        // Arrange
        Envio envio2 = Envio.builder().
                id(UUID.randomUUID())
                .user(user)
                .nomeRemetente("Lucas Costa")
                .cepOrigem("12312312")
                .cepDestino("45645656")
                .valorPAC(new BigDecimal("20.00"))
                .prazoPAC(5)
                .valorSEDEX(new BigDecimal("40.00"))
                .prazoSEDEX(2)
                .larguraCaixa(10)
                .alturaCaixa(10)
                .comprimentoCaixa(10)
                .peso(1)
                .build();
        user.setEnvios(List.of(envio2, envioSaved));
        when(token.getName()).thenReturn(userId.toString());
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act
        List<FindQuoteResponseDto> result = envioService.findAllShippingQuotesByUser(token);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result.getFirst().nomeRemetente()).isEqualTo("Lucas Costa");
        assertThat(result.getLast().nomeRemetente()).isEqualTo("Lucas Costa");
        verify(userRepository).findById(userId);
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException quando usuário não encontrado")
    void shouldThrowExceptionWhenUserNotFoundInFindAllShippingsByUser() {
        // Arrange
        when(token.getName()).thenReturn(userId.toString());
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> envioService.findAllShippingQuotesByUser(token))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Usuário não encontrado");
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException quando cotação não encotrada para update")
    void shouldThrowExceptionWhenQuoteNotFoundInUpdateShippingQuote() {
        // Arrange
        when(envioRepository.findById(envioId)).thenReturn(Optional.empty());

        //Act & Assert
        assertThatThrownBy(() -> envioService.updateShippingQuote(envioId, shippingRequestDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Cotação de frete não encontrada");
        verify(envioRepository, never()).save(any());
        verifyNoInteractions(shippingIntegration, cepValidationIntegration);
    }

    @Test
    @DisplayName("Deve buscar todas as cotações")
    void shouldFindAllShippingQuotes() {
        // Arrange
        Envio envio2 = Envio.builder().
                id(UUID.randomUUID())
                .user(user)
                .nomeRemetente("Maria Santos")
                .cepOrigem("12312312")
                .cepDestino("45645656")
                .valorPAC(new BigDecimal("20.00"))
                .prazoPAC(5)
                .valorSEDEX(new BigDecimal("40.00"))
                .prazoSEDEX(2)
                .larguraCaixa(10)
                .alturaCaixa(10)
                .comprimentoCaixa(10)
                .peso(1)
                .build();
        List<Envio> envios = List.of(envioSaved, envio2);
        when(envioRepository.findAll()).thenReturn(envios);

        // Act
        List<FindQuoteResponseDto> result = envioService.findAllShippingQuotes();

        // Assert
        assertThat(result).hasSize(2);
        verify(envioRepository).findAll();
    }

    @Test
    @DisplayName("Deve atualizar cotação de frete com sucesso")
    void shouldUpdateShippingQuoteSuccessfully() {
        // Arrange
        Envio existingEnvio = Envio.builder()
                .id(EnvioServiceTest.this.envioId)
                .user(user)
                .nomeRemetente("Lucas Costa")
                .cepOrigem("12312312")
                .cepDestino("45645645").larguraCaixa(15.0)
                .alturaCaixa(10.0)
                .comprimentoCaixa(20.0)
                .peso(1.5)
                .valorPAC(new BigDecimal("25.50"))
                .prazoPAC(5)
                .valorSEDEX(new BigDecimal("45.00"))
                .prazoSEDEX(2)
                .build();
        when(envioRepository.findById(EnvioServiceTest.this.envioId)).thenReturn(Optional.of(existingEnvio));
        doNothing().when(cepValidationIntegration).isCepValid(shippingRequestDto);
        when(shippingIntegration.calculateQuote(shippingRequestDto)).thenReturn(envioQuoted);
        when(envioRepository.save(any(Envio.class))).thenReturn(envioSaved);

        // Act
        ShippingResponseDto result = envioService.updateShippingQuote(EnvioServiceTest.this.envioId, shippingRequestDto);

        // Assert
        assertThat(result).isNotNull();
        verify(envioRepository).findById(envioId);
        verify(cepValidationIntegration).isCepValid(shippingRequestDto);
        verify(shippingIntegration).calculateQuote(shippingRequestDto);
        verify(envioRepository).save(any(Envio.class));
    }

    @Test
    @DisplayName("Deve deletar cotação com sucesso quando pertencente ao usuário autenticado")
    void shouldDeleteShippingWhenUserIsOwner() {
        // Arrange
        when(token.getName()).thenReturn(userId.toString());
        when(token.getTokenAttributes()).thenReturn(Map.of("scope", "ROLE_USER"));
        when(envioRepository.findById(envioId)).thenReturn(Optional.of(envioSaved));
        doNothing().when(envioRepository).delete(envioSaved);

        // Act
        envioService.deleteShippingById(envioId, token);

        // Assert
        verify(envioRepository).findById(envioId);
        verify(envioRepository).delete(envioSaved);
    }

    @Test
    @DisplayName("Deve deletar cotação de outro usuário com sucesso quando o usuário autenticado é admin")
    void shouldDeleteShippingWhenUserIsAdmin() {
        // Arrange
        UUID differentUserId = UUID.randomUUID();
        when(token.getName()).thenReturn(differentUserId.toString());
        when(token.getTokenAttributes()).thenReturn(Map.of("scope", "ROLE_ADMIN"));
        when(envioRepository.findById(envioId)).thenReturn(Optional.of(envioSaved));
        doNothing().when(envioRepository).delete(envioSaved);

        // Act
        envioService.deleteShippingById(envioId, token);

        // Assert
        verify(envioRepository).findById(envioId);
        verify(envioRepository).delete(envioSaved);
    }

    @Test
    @DisplayName("Deve lançar ForbiddenAccessException ao tentar deletar cotação sem autorização")
    void shouldThrowExceptionWhenDeletingWithoutAuthorization() {
        // Arrange
        UUID differentUserId = UUID.randomUUID();
        when(token.getName()).thenReturn(differentUserId.toString());
        when(token.getTokenAttributes()).thenReturn(Map.of("scope", "ROLE_USER"));
        when(envioRepository.findById(envioId)).thenReturn(Optional.of(envioSaved));

        // Act & Assert
        assertThatThrownBy(() -> envioService.deleteShippingById(envioId, token))
                .isInstanceOf(ForbiddenAccessException.class)
                .hasMessageContaining("Usuário não tem autorização para realizar esta ação");
        verify(envioRepository).findById(envioId);
        verify(envioRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException ao tentar deletar cotação inexistente")
    void shouldThrowExceptionWhenDeletingNonExistentShipping() {
        // Arrange
        when(token.getName()).thenReturn(userId.toString());
        when(envioRepository.findById(envioId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> envioService.deleteShippingById(envioId, token))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Cotação de frete não encontrada");
    }
}