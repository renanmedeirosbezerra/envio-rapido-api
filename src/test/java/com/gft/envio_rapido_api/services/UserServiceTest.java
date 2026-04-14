package com.gft.envio_rapido_api.services;

import com.gft.envio_rapido_api.dto.requests.UserRequestDto;
import com.gft.envio_rapido_api.dto.response.UserResponseDto;
import com.gft.envio_rapido_api.exceptions.BusinessException;
import com.gft.envio_rapido_api.exceptions.ForbiddenAccessException;
import com.gft.envio_rapido_api.exceptions.ResourceNotFoundException;
import com.gft.envio_rapido_api.models.User;
import com.gft.envio_rapido_api.repositories.UserRepository;
import com.gft.envio_rapido_api.utils.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtAuthenticationToken token;

    @InjectMocks
    private UserService userService;

    private UserRequestDto userRequestDto;
    private User user;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();

        userRequestDto = new UserRequestDto(
                "Maria Silva",
                "maria@email.com",
                "senha123",
                "11999999999"
        );

        user = User.builder()
                .id(userId)
                .name("Maria Silva")
                .email("maria@email.com")
                .password("encodedPassword")
                .phone("11999999999")
                .role(new HashSet<>(Set.of(Role.ROLE_USER)))
                .build();
    }

    @Test
    @DisplayName("Deve criar usuário com sucesso")
    void shouldCreateUserSuccessfully() {
        // Arrange
        when(userRepository.existsByEmail(userRequestDto.email())).thenReturn(false);
        when(passwordEncoder.encode(userRequestDto.password())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);

        // Act
        UserResponseDto result = userService.createUser(userRequestDto);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo("Maria Silva");
        assertThat(result.email()).isEqualTo("maria@email.com");
        assertThat(result.phone()).isEqualTo("11999999999");
        verify(userRepository).existsByEmail(userRequestDto.email());
        verify(passwordEncoder).encode(userRequestDto.password());
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Deve lançar EmailAlreadyExistsException ao tentar criar usuário com email já cadastrado no banco de dados")
    void shouldThrowExceptionWhenEmailAlreadyExists() {
        // Arrange
        when(userRepository.existsByEmail(userRequestDto.email())).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> userService.createUser(userRequestDto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Email já cadastrado");
        verify(userRepository).existsByEmail(userRequestDto.email());
        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve buscar usuário por Id com sucesso")
    void shouldFindUserByIdSuccessfully() {
        // Arrange
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act
        UserResponseDto result = userService.findUserById(userId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(userId.toString());
        assertThat(result.name()).isEqualTo("Maria Silva");
        assertThat(result.email()).isEqualTo("maria@email.com");
        verify(userRepository).findById(userId);
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException quando usuário não for encontrado por Id")
    void shouldThrowExceptionWhenUserNotFoundById() {
        // Arrange
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> userService.findUserById(userId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Usuário não encontrado");
        verify(userRepository).findById(userId);
    }

    @Test
    @DisplayName("Deve buscar todos os usuários com sucesso")
    void shouldFindAllUsersSuccessfully() {
        // Arrange
        User user2 = User.builder()
                .id(UUID.randomUUID())
                .name("Pedro Pereira")
                .email("pedro@email.com")
                .password("encodedPassword")
                .phone("11888888888")
                .role(Set.of(Role.ROLE_USER))
                .build();
        List<User> users = List.of(user, user2);
        when(userRepository.findAll()).thenReturn(users);

        // Act
        List<UserResponseDto> result = userService.findAllUsers();

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result.getFirst().name()).isEqualTo("Maria Silva");
        assertThat(result.getLast().name()).isEqualTo("Pedro Pereira");
        verify(userRepository).findAll();
    }

    @Test
    @DisplayName("Deve promover usuário para ADMIN com sucesso")
    void shouldPromoteUserToAdminSuccessfully() {
        // Arrange
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        // Act
        userService.promoteUserToAdmin(userId);

        // Assert
        assertThat(user.getRole()).contains(Role.ROLE_ADMIN);
        verify(userRepository).findById(userId);
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException ao tentar promover usuário inexistente")
    void shouldThrowExceptionWhenPromotingNonExistentUser() {
        // Arrange
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> userService.promoteUserToAdmin(userId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Usuário não encontrado");
        verify(userRepository).findById(userId);
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve lançar BusinessException ao tentar promover usuários que já possui permissões de administrador")
    void shouldThrowExceptionWhenPromotingAnAdministrator(){
        // Arrange
        user.getRole().add(Role.ROLE_ADMIN);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act & Assert
        assertThatThrownBy(() -> userService.promoteUserToAdmin(userId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Usuário já possui permissões de administrador");
        verify(userRepository).findById(userId);
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve atualizar próprio usuário autenticado com sucesso")
    void shouldUpdateUserSuccessfully() {
        // Arrange
        UserRequestDto updateDto = UserRequestDto.builder()
                .name("Maria Silva Atualizado")
                .email("maria.novo@email.com")
                .password("novaSenha123")
                .phone("11977777777")
                .build();
        when(token.getName()).thenReturn(userId.toString());
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmailAndIdNot(updateDto.email(), userId)).thenReturn(false);
        when(passwordEncoder.encode(updateDto.password())).thenReturn("newEncodedPassword");
        when(userRepository.save(user)).thenReturn(user);

        // Act
        UserResponseDto result = userService.updateUser(token, userId, updateDto);

        // Assert
        assertThat(result).isNotNull();
        verify(userRepository).findById(userId);
        verify(userRepository).existsByEmailAndIdNot(updateDto.email(), userId);
        verify(passwordEncoder).encode(updateDto.password());
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("Deve atualizar outro usuário quando usuário autenticado tiver permissão de administrador")
    void shouldUpdateUserWhenAdmin() {
        // Arrange
        UserRequestDto updateDto = UserRequestDto.builder()
                .name("Maria Silva Atualizado")
                .email("maria.novo@email.com")
                .password("novaSenha123")
                .phone("11977777777")
                .build();
        UUID differentUserId = UUID.randomUUID();
        when(token.getName()).thenReturn(differentUserId.toString());
        when(token.getTokenAttributes()).thenReturn(Map.of("scope", "ROLE_ADMIN"));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        // Act
        UserResponseDto result = userService.updateUser(token, userId, updateDto);

        // Assert
        assertThat(result).isNotNull();
        verify(userRepository).findById(userId);
        verify(userRepository).existsByEmailAndIdNot(updateDto.email(), userId);
        verify(passwordEncoder).encode(updateDto.password());
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("Deve lançar ForbiddenAccessException ao tentar atualizar outro usuário sem permissão")
    void shouldThrowExceptionWhenUpdatinWithoutAuthorization() {
        // Arrange
        UserRequestDto updateDto = UserRequestDto.builder()
                .name("Maria Silva Atualizado")
                .email("maria.novo@email.com")
                .password("novaSenha123")
                .phone("11977777777")
                .build();
        UUID differentUserId = UUID.randomUUID();
        when(token.getName()).thenReturn(differentUserId.toString());
        when(token.getTokenAttributes()).thenReturn(Map.of("scope", "ROLE_USER"));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act & Assert
        assertThatThrownBy(() -> userService.updateUser(token, userId, updateDto))
                .isInstanceOf(ForbiddenAccessException.class)
                .hasMessageContaining("Usuário não tem autorização para realizar esta ação");
        verify(userRepository).findById(userId);
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve lançar EmailAlreadyExistsException ao atualizar com email já cadastrado no banco de dados")
    void shouldThrowExceptionWhenUpdatingWithExistingEmail() {
        // Arrange
        UserRequestDto updateDto = UserRequestDto.builder()
                .name("Maria Silva")
                .email("maria.novo@email.com")
                .password("novaSenha123")
                .phone("11977777777")
                .build();
        when(token.getName()).thenReturn(userId.toString());
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmailAndIdNot(updateDto.email(), userId)).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> userService.updateUser(token, userId, updateDto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Email já cadastrado");
        verify(userRepository).findById(userId);
        verify(userRepository).existsByEmailAndIdNot(updateDto.email(), userId);
        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException ao atualizar usuário inexistente")
    void shouldThrowExceptionWhenUpdatingNonExistentUser() {
        // Arrange
        when(token.getName()).thenReturn(userId.toString());
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> userService.updateUser(token, userId, userRequestDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Usuário não encontrado");
        verify(userRepository).findById(userId);
        verify(userRepository, never()).existsByEmailAndIdNot(any(), any());
    }

    @Test
    @DisplayName("Deve deletar o próprio usuário autenticado")
    void shouldDeleteUserWhenSelfDeletion() {
        // Arrange
        when(token.getName()).thenReturn(userId.toString());
        when(token.getTokenAttributes()).thenReturn(Map.of("scope", "ROLE_USER"));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        doNothing().when(userRepository).delete(user);

        // Act
        userService.deleteUser(token, userId);

        // Assert
        verify(userRepository).findById(userId);
        verify(userRepository).delete(user);
    }

    @Test
    @DisplayName("Deve deletar outro usuário quando usuário autenticado tiver permissão de administrador")
    void shouldDeleteUserWhenAdmin() {
        // Arrange
        UUID differentUserId = UUID.randomUUID();
        when(token.getName()).thenReturn(differentUserId.toString());
        when(token.getTokenAttributes()).thenReturn(Map.of("scope", "ROLE_ADMIN"));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        doNothing().when(userRepository).delete(user);

        // Act
        userService.deleteUser(token, userId);

        // Assert
        verify(userRepository).findById(userId);
        verify(userRepository).delete(user);
    }

    @Test
    @DisplayName("Deve lançar ForbiddenAccessException ao tentar deletar outro usuário sem permissão")
    void shouldThrowExceptionWhenDeletingWithoutAuthorization() {
        // Arrange
        UUID differentUserId = UUID.randomUUID();
        when(token.getName()).thenReturn(differentUserId.toString());
        when(token.getTokenAttributes()).thenReturn(Map.of("scope", "ROLE_USER"));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act & Assert
        assertThatThrownBy(() -> userService.deleteUser(token, userId))
                .isInstanceOf(ForbiddenAccessException.class)
                .hasMessageContaining("Usuário não tem autorização para realizar esta ação");
        verify(userRepository).findById(userId);
        verify(userRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException ao tentar deletar usuário inexistente")
    void shouldThrowExceptionWhenDeletingNonExistentUser() {
        // Arrange
        when(token.getName()).thenReturn(userId.toString());
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> userService.deleteUser(token, userId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Usuário não encontrado");
        verify(userRepository).findById(userId);
        verify(userRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Deve retornar Status OK quando buscar se usuário existe pelo Id")
    void shouldReturnOkStatusWhenUserExistsById(){
        // Arrange
        when(userRepository.existsById(userId)).thenReturn(true);

        // Act
        HttpStatus result = userService.existsById(userId);

        // Assert
        assertThat(result).isEqualTo(HttpStatus.OK);
        verify(userRepository).existsById(userId);
    }

    @Test
    @DisplayName("Deve retornar Status NOT_FOUND quando buscar se usuário existe pelo Id")
    void shouldReturnNotFoundStatusWhenUserExistsById(){
        // Arrange
        when(userRepository.existsById(userId)).thenReturn(false);

        // Act
        HttpStatus result = userService.existsById(userId);

        // Assert
        assertThat(result).isEqualTo(HttpStatus.NOT_FOUND);
        verify(userRepository).existsById(userId);
    }
}