package com.gft.envio_rapido_api.services;

import com.gft.envio_rapido_api.dto.requests.LoginRequestDto;
import com.gft.envio_rapido_api.exceptions.UnauthorizedException;
import com.gft.envio_rapido_api.models.User;
import com.gft.envio_rapido_api.repositories.UserRepository;
import com.gft.envio_rapido_api.utils.JwtUtil;
import com.gft.envio_rapido_api.utils.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService - Testes Unitários")
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    private LoginRequestDto loginRequestDto;
    private User user;
    private String token;

    @BeforeEach
    void setUp() {
        loginRequestDto = new LoginRequestDto("joao@email.com", "senha123");

        user = User.builder()
                .id(UUID.randomUUID())
                .name("João Silva")
                .email("joao@email.com")
                .password("encodedPassword")
                .phone("11999999999")
                .role(new HashSet<>(Set.of(Role.ROLE_USER)))
                .build();

        token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ";
    }

    @Test
    @DisplayName("Deve autenticar usuário com sucesso")
    void shouldAuthenticateUserSuccessfully() {
        // Arrange
        when(userRepository.findByEmail(loginRequestDto.email())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(loginRequestDto.password(), user.getPassword())).thenReturn(true);
        when(jwtUtil.generateToken(user.getId().toString(), user.getRole())).thenReturn(token);

        // Act
        String result = authService.authenticate(loginRequestDto);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(token);
        verify(userRepository).findByEmail(loginRequestDto.email());
        verify(passwordEncoder).matches(loginRequestDto.password(), user.getPassword());
        verify(jwtUtil).generateToken(user.getId().toString(), user.getRole());
    }

    @Test
    @DisplayName("Deve lançar UnauthorizedException quando email não for encontrado")
    void shouldThrowExceptionWhenEmailNotFound() {
        // Arrange
        when(userRepository.findByEmail(loginRequestDto.email())).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> authService.authenticate(loginRequestDto))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("Email ou senha incorreto");
        verify(userRepository).findByEmail(loginRequestDto.email());
        verifyNoInteractions(passwordEncoder, jwtUtil);
    }

    @Test
    @DisplayName("Deve lançar UnauthorizedException quando senha estiver incorreta")
    void shouldThrowExceptionWhenPasswordIsIncorrect() {
        // Arrange
        when(userRepository.findByEmail(loginRequestDto.email())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(loginRequestDto.password(), user.getPassword())).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> authService.authenticate(loginRequestDto))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("Email ou senha incorreto");
        verify(userRepository).findByEmail(loginRequestDto.email());
        verify(passwordEncoder).matches(loginRequestDto.password(), user.getPassword());
        verifyNoInteractions(jwtUtil);
    }

    @Test
    @DisplayName("Deve autenticar usuário ADMIN com sucesso")
    void shouldAuthenticateAdminUserSuccessfully() {
        // Arrange
        user.getRole().add(Role.ROLE_ADMIN);
        when(userRepository.findByEmail(loginRequestDto.email())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(loginRequestDto.password(), user.getPassword())).thenReturn(true);
        when(jwtUtil.generateToken(user.getId().toString(), user.getRole())).thenReturn(token);

        // Act
        String result = authService.authenticate(loginRequestDto);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(token);
        verify(jwtUtil).generateToken(user.getId().toString(), user.getRole());
    }
}