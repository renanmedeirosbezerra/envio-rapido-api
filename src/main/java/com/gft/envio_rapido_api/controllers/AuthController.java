package com.gft.envio_rapido_api.controllers;

import com.gft.envio_rapido_api.dto.errors.ErrorResponseDto;
import com.gft.envio_rapido_api.dto.errors.ValidationErrorDto;
import com.gft.envio_rapido_api.dto.requests.LoginRequestDto;
import com.gft.envio_rapido_api.dto.response.LoginResponse;
import com.gft.envio_rapido_api.services.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/login")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Autenticação de usuários cadastrados pelo email e senha.")
public class AuthController {
    private final AuthService authService;

    @Operation(summary = "Autentica usuário.",
            description = """
                    A partir do email e senha informado, realiza a verificação da existência e validade do usuário no banco de dados e gera um token autenticado.
                    
                    Para fins de testes, ao iniciar a aplicação já é gerado um usuário com permissões de administrador:
                    
                    email: admin@admin.com
                    
                    password: admin123""")
    @ApiResponse(responseCode = "200", description = "Usuário autenticado e retorna token autenticado com sucesso.")
    @ApiResponse(responseCode = "400", description = "Erro de validação dos dados inseridos nos campos obrigatórios da requisição.",
            content = @Content(schema = @Schema(implementation = ValidationErrorDto.class)))
    @ApiResponse(responseCode = "401", description = "Usuário não autorizado, email ou senha incorreto.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @PostMapping
    public ResponseEntity<LoginResponse> authenticate (@Valid @RequestBody LoginRequestDto loginRequestDto) {
        String token = authService.authenticate(loginRequestDto);
        return ResponseEntity.ok().body(new LoginResponse(token));
    }
}
