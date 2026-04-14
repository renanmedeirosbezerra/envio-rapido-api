package com.gft.envio_rapido_api.services;

import com.gft.envio_rapido_api.dto.requests.UserRequestDto;
import com.gft.envio_rapido_api.dto.response.UserResponseDto;
import com.gft.envio_rapido_api.exceptions.BusinessException;
import com.gft.envio_rapido_api.exceptions.ForbiddenAccessException;
import com.gft.envio_rapido_api.exceptions.ResourceNotFoundException;
import com.gft.envio_rapido_api.mappers.UserMapper;
import com.gft.envio_rapido_api.models.User;
import com.gft.envio_rapido_api.repositories.UserRepository;
import com.gft.envio_rapido_api.utils.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponseDto createUser(UserRequestDto userRequestDto) {
        if (userRepository.existsByEmail(userRequestDto.email())) {
            throw new BusinessException("INVALID_EMAIL", "Email já cadastrado");
        }
        User user = UserMapper.toEntity(userRequestDto);
        user.setPassword(passwordEncoder.encode(userRequestDto.password()));
        return UserMapper.toDto(userRepository.save(user));
    }

    public UserResponseDto findUserById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
        return UserMapper.toDto(user);
    }

    public List<UserResponseDto> findAllUsers() {
        List<User> users = userRepository.findAll();
        return users.stream()
                .map(UserMapper::toDto)
                .toList();
    }

    public void promoteUserToAdmin(UUID id) {
        User user = userRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Usuário não encontrado"));
        if(user.getRole().contains(Role.ROLE_ADMIN)) {
            throw new BusinessException("INVALID_PROMOTION", "Usuário já possui permissões de administrador");
        }
        user.getRole().add(Role.ROLE_ADMIN);
        userRepository.save(user);
    }

    public UserResponseDto updateUser(JwtAuthenticationToken token, UUID id, UserRequestDto userRequestDto) {
        UUID idToken = UUID.fromString(token.getName());
        String scopesToken = (String) token.getTokenAttributes().get("scope");
        User userToUpdate = userRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Usuário não encontrado"));
        if(userToUpdate.getId().equals(idToken) || scopesToken.contains("ROLE_ADMIN")){
            if(userRepository.existsByEmailAndIdNot(userRequestDto.email(), id)) {
                throw new BusinessException("INVALID_EMAIL", "Email já cadastrado");
            }
            userToUpdate.setName(userRequestDto.name());
            userToUpdate.setEmail(userRequestDto.email());
            userToUpdate.setPassword(passwordEncoder.encode(userRequestDto.password()));
            userToUpdate.setPhone(userRequestDto.phone());
            return UserMapper.toDto(userRepository.save(userToUpdate));
        }else{
            throw new ForbiddenAccessException("Usuário não tem autorização para realizar esta ação");
        }
    }

    public void deleteUser(JwtAuthenticationToken token, UUID id) {
        UUID idToken = UUID.fromString(token.getName());
        String scopesToken = (String) token.getTokenAttributes().get("scope");
        User userToDelete = userRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Usuário não encontrado"));
        if(userToDelete.getId().equals(idToken) || scopesToken.contains("ROLE_ADMIN")){
            userRepository.delete(userToDelete);
        }else{
            throw new ForbiddenAccessException("Usuário não tem autorização para realizar esta ação");
        }
    }

    public HttpStatus existsById(UUID id) {
        boolean exists = userRepository.existsById(id);
        return exists ? HttpStatus.OK : HttpStatus.NOT_FOUND;
    }
}