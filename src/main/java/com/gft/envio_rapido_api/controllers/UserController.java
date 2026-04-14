package com.gft.envio_rapido_api.controllers;

import com.gft.envio_rapido_api.dto.errors.ErrorResponseDto;
import com.gft.envio_rapido_api.dto.errors.ValidationErrorDto;
import com.gft.envio_rapido_api.dto.requests.UserRequestDto;
import com.gft.envio_rapido_api.dto.response.UserResponseDto;
import com.gft.envio_rapido_api.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Usuários", description = "Endpoints para gestão e permissões de usuários.")
public class UserController {
    private final UserService userService;

    @Operation(summary = "Cria um novo usuário.", description = "Cria e salva um novo usuário no banco de dados com permissões de USER.")
    @ApiResponse(responseCode = "201", description = "Usuário criado com sucesso.")
    @ApiResponse(responseCode = "400", description = "Erro de validação dos dados inseridos nos campos obrigatórios da requisição",
            content = @Content(schema = @Schema(implementation = ValidationErrorDto.class)))
    @ApiResponse(responseCode = "409", description = "Email inserido já existe no banco de dados",
            content = @Content(schema = @Schema(implementation = ValidationErrorDto.class)))
    @PostMapping
    public ResponseEntity<UserResponseDto> createUser(@Valid @RequestBody UserRequestDto userRequestDto) {
        UserResponseDto response = userService.createUser(userRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Busca um usuário pelo Id.", description = "Retorna os dados de um usuário pelo Id informado.")
    @ApiResponse(responseCode = "200", description = "Usuário encontrado e retornado dados com sucesso.")
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado no banco de dados pelo Id informado.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> findUserById(@PathVariable UUID id) {
        UserResponseDto response = userService.findUserById(id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "Lista todos os usuários cadastrados.",
            description = "Retorna uma lista com os dados de todos os usuários cadastrados. Requer permissões de administrador.")
    @ApiResponse(responseCode = "200", description = "Lista de todos os usuários retornada com sucesso.")
    @ApiResponse(responseCode = "403", description = "Acesso negado por falta de permissões de administrador.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @GetMapping("/all")
    @PreAuthorize("hasAuthority(\"SCOPE_ROLE_ADMIN\")")
    public ResponseEntity<List<UserResponseDto>> findAllUsers() {
        List<UserResponseDto> response = userService.findAllUsers();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "Promove um usuário para administrador.",
            description = "Adiciona permissões de administrador ao usuário informado pelo Id. Requer permissões de administrador.")
    @ApiResponse(responseCode = "204", description = "Usuário promovido com sucesso.")
    @ApiResponse(responseCode = "403", description = "Acesso negado por falta de permissões de administrador.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado no banco de dados pelo Id informado.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @ApiResponse(responseCode = "409", description = "Usuário já possui permissões de administrador.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @PatchMapping("/promote/{id}")
    @PreAuthorize("hasAuthority(\"SCOPE_ROLE_ADMIN\")")
    public ResponseEntity<Void> promoteUserToAdmin(@PathVariable UUID id) {
        userService.promoteUserToAdmin(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @Operation(summary = "Atualiza informações do usuário.",
            description ="""
                    Atualiza o próprio usuário autenticado pelo Id.
                    Atualiza outro usuário pelo Id informado, requer permissões de administrador.""")
    @ApiResponse(responseCode = "200", description = "Usuário atualizado com sucesso")
    @ApiResponse(responseCode = "400", description = "Erro de validação dos dados inseridos nos campos obrigatórios da requisição",
            content = @Content(schema = @Schema(implementation = ValidationErrorDto.class)))
    @ApiResponse(responseCode = "403", description = "Usuário sem permissões para realizar esse comando.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @ApiResponse(responseCode = "409", description = "Email inserido já existe no banco de dados.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDto> updateUser(
            JwtAuthenticationToken token,
            @PathVariable UUID id,
            @Valid @RequestBody UserRequestDto userRequestDto) {
        UserResponseDto response = userService.updateUser(token, id, userRequestDto);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "Deleta usuário.",
            description = """
                    Deleta o próprio usuário autenticado pelo Id.
                    Deleta outro usuário pelo Id informado, requer permissões de administrador.""")
    @ApiResponse(responseCode = "204", description = "Usuário deletado com sucesso.")
    @ApiResponse(responseCode = "403", description = "Usuário sem permissões para realizar esse comando.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado no banco de dados pelo Id informado.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            JwtAuthenticationToken token,
            @PathVariable UUID id) {
        userService.deleteUser(token, id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @Operation(summary = "Verifica se um usuário existe", description = "Verifica pelo Id informado se um usuário existe.")
    @ApiResponse(responseCode = "200", description = "Usuário existe.")
    @ApiResponse(responseCode = "404", description = "Usuário não existe pelo Id informado")
    @RequestMapping(value = "/{id}", method = RequestMethod.HEAD)
    public ResponseEntity<Void> headUser(@PathVariable UUID id) {
        HttpStatus status = userService.existsById(id);
        return ResponseEntity.status(status).build();
    }

    @Operation(summary = "Retorna os métodos HTTP suportados", description = "Retorna pelos headers os métodos suportados no endpoint /api/users")
    @ApiResponse(responseCode = "200", description = "Métodos retornados com sucesso")
    @RequestMapping(method = RequestMethod.OPTIONS)
    public ResponseEntity<Void> options() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Allow", "GET, POST, PATCH, PUT, DELETE, OPTIONS, HEAD");
        return ResponseEntity.ok().headers(headers).build();
    }
}
