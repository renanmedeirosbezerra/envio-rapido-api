package com.gft.envio_rapido_api.controllers;

import com.gft.envio_rapido_api.dto.errors.ErrorResponseDto;
import com.gft.envio_rapido_api.dto.errors.ValidationErrorDto;
import com.gft.envio_rapido_api.dto.requests.ShippingRequestDto;
import com.gft.envio_rapido_api.dto.response.FindQuoteResponseDto;
import com.gft.envio_rapido_api.dto.response.ShippingResponseDto;
import com.gft.envio_rapido_api.services.EnvioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
@RequestMapping("/api/envios")
@RequiredArgsConstructor
@Tag(name = "Cotação de Fretes", description = "Endpoints para cotação de fretes e gestão dos orçamentos.")
public class EnvioController {
    private final EnvioService envioService;

    @Operation(summary = "Calcula cotação de frete.",
            description = "Dado as dimensões da caixa de envio e informado CEP de origem e destino, " +
                    "valida e retorna a cotação do frete por PAC e SEDEX a partir da integração com API externa.")
    @ApiResponse(responseCode = "201", description = "Cotação de frete realizada e salva com sucesso no banco de dados.")
    @ApiResponse(responseCode = "400", description = "VALIDATION_ERROR = Erro de validação dos dados inseridos nos campos obrigatórios da requisição.",
            content = @Content(schema = @Schema(implementation = ValidationErrorDto.class)))
    @ApiResponse(responseCode = "404", description = """
        Possíveis erros BAD_REQUEST:
        - Usuário remetente não encontrado no banco de dados;
        - Cep informado inválido e não encontrado pela API de validação externa;
        - Resposta da integração com API externa de cotação de frete vazia.
        """,
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @ApiResponse(responseCode = "424", description = "Erro ao consultar API externa de validação de CEP ou de cotação de frete.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @PostMapping
    public ResponseEntity<ShippingResponseDto> calculateShippingQuote(
            JwtAuthenticationToken token,
            @Valid @RequestBody ShippingRequestDto shippingRequestDto) {
        ShippingResponseDto response = envioService.calculateShippingQuote(token, shippingRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Busca uma cotação de frete pelo Id.", description = "Retorna os dados da solicitação e cálculo da cotação pelo Id informado.")
    @ApiResponse(responseCode = "200", description = "Cotação de frete encontrado e retornado dados com sucesso.")
    @ApiResponse(responseCode = "404", description = "Cotação de frete não encontrada no banco de dados pelo Id informado.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @GetMapping("/{id}")
    public ResponseEntity<ShippingResponseDto> findShippingQuoteById(@PathVariable UUID id){
        ShippingResponseDto response = envioService.findShippingQuoteById(id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "Busca todas as cotações de frete pelo usuário.",
            description = "Retorna uma lista de todas as cotações de frete realizada pelo usuário autenticado.")
    @ApiResponse(responseCode = "200", description = "Lista de todas as cotações de fretes do usuário retornada com sucesso.")
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado no banco de dados.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @GetMapping("/user")
    public ResponseEntity<List<FindQuoteResponseDto>> findAllShippingQuotesByUser(JwtAuthenticationToken token){
        List<FindQuoteResponseDto> response = envioService.findAllShippingQuotesByUser(token);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "Busca todas as cotações de frete.",
            description = "Retorna uma lista com todos os dados das cotações de fretes registradas no banco de dados. Requer permissões de administrador")
    @ApiResponse(responseCode = "200", description = "Lista de todas as cotações de fretes retornado com sucesso.")
    @ApiResponse(responseCode = "403", description = "Acesso negado por falta de permissões de administrador.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @GetMapping("/all")
    @PreAuthorize("hasAuthority(\"SCOPE_ROLE_ADMIN\")")
    public ResponseEntity<List<FindQuoteResponseDto>> findAllShippingQuotes() {
        List<FindQuoteResponseDto> response = envioService.findAllShippingQuotes();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "Atualiza a requisição de cotação de frete",
            description = "Atualiza os dados da solicitação, recalcula e retorna a cotação de frete a partir das novas informações.")
    @ApiResponse(responseCode = "201", description = "Cotação de frete realizada e atualizada com sucesso no banco de dados.")
    @ApiResponse(responseCode = "400", description = "VALIDATION_ERROR = Erro de validação dos dados inseridos nos campos obrigatórios da requisição.",
            content = @Content(schema = @Schema(implementation = ValidationErrorDto.class)))
    @ApiResponse(responseCode = "404", description = """
        Possíveis erros BAD_REQUEST:
        - Cotação de frete informada pelo Id não encontrada no banco de dados;
        - Cep informado inválido e não encontrado pela API de validação externa;
        - Resposta da integração com API externa de cotação de frete vazia.
        """,
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @ApiResponse(responseCode = "424", description = "Erro ao consultar API externa de validação de CEP ou de cotação de frete.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @PutMapping("/{id}")
    public ResponseEntity<ShippingResponseDto> updateShippingQuote(
            @PathVariable UUID id,
            @Valid @RequestBody ShippingRequestDto shippingRequestDto) {
        ShippingResponseDto response = envioService.updateShippingQuote(id, shippingRequestDto);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "Deleta cotação de frete.",
            description = """
                    Deleta uma cotação de frete informada pelo Id do próprio usuário autenticado.
                    Deleta uma cotação de frete pelo Id informado de qualquer usuário. Requer permissões de administrador.""")
    @ApiResponse(responseCode = "204", description = "Cotação de frete deletada com sucesso.")
    @ApiResponse(responseCode = "403", description = "Usuário sem permissões para realizar esse comando.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @ApiResponse(responseCode = "404", description = "Cotação de frete não encontrada no banco de dados pelo Id informado.",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteShippingQuoteById(
            @PathVariable UUID id,
            JwtAuthenticationToken token) {
        envioService.deleteShippingById(id, token);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @Operation(summary = "Retorna os métodos HTTP suportados", description = "Retorna pelos headers os métodos suportados no endpoint /api/envios")
    @ApiResponse(responseCode = "200", description = "Métodos retornados com sucesso")
    @RequestMapping(method = RequestMethod.OPTIONS)
    public ResponseEntity<Void> options() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Allow", "GET, POST, PUT, DELETE, OPTIONS");
        return ResponseEntity.ok().headers(headers).build();
    }
}
