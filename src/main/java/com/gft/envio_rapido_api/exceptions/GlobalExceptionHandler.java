package com.gft.envio_rapido_api.exceptions;

import com.gft.envio_rapido_api.dto.errors.ErrorResponseDto;
import com.gft.envio_rapido_api.dto.errors.ValidationErrorDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorDto> handleValidationException(
            MethodArgumentNotValidException ex, WebRequest request){
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        ValidationErrorDto errorDto = ValidationErrorDto.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .error("VALIDATION_ERROR")
                .message("Erro de validação nos campos: ")
                .errors(errors)
                .path(extractPath(request))
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.badRequest().body(errorDto);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGenericException(
            Exception ex, WebRequest request) {
        ErrorResponseDto errorDto = ErrorResponseDto.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error("INTERNAL_SERVER_ERROR")
                .message("Ocorreu um erro inesperado.")
                .path(extractPath(request))
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorDto);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponseDto> handleBusinessException(
            BusinessException ex, WebRequest request) {
        ErrorResponseDto errorDto = ErrorResponseDto.builder()
                .status(HttpStatus.CONFLICT.value())
                .error(ex.getCode())
                .message(ex.getMessage())
                .path(extractPath(request))
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorDto);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleResourceNotFoundException(
            ResourceNotFoundException ex, WebRequest request) {
        ErrorResponseDto errorDto = ErrorResponseDto.builder()
                .status(HttpStatus.NOT_FOUND.value())
                .error("NOT_FOUND")
                .message(ex.getMessage())
                .path(extractPath(request))
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorDto);
    }

    @ExceptionHandler(ExternalCLientIntegrationException.class)
    public ResponseEntity<ErrorResponseDto> handleExternalClientIntegrationException(
            ExternalCLientIntegrationException ex, WebRequest request) {
        ErrorResponseDto errorDto = ErrorResponseDto.builder()
                .status(HttpStatus.FAILED_DEPENDENCY.value())
                .error("CLIENT_INTEGRATION_FAILED")
                .message(ex.getMessage())
                .path(extractPath(request))
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.FAILED_DEPENDENCY).body(errorDto);
    }


    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorResponseDto> handleUnauthorizedException(
            UnauthorizedException ex, WebRequest request) {
        ErrorResponseDto errorDto = ErrorResponseDto.builder()
                .status(HttpStatus.UNAUTHORIZED.value())
                .error("UNAUTHORIZED")
                .message(ex.getMessage())
                .path(extractPath(request))
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorDto);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponseDto> handleAccessDeniedException(
            AccessDeniedException ex, WebRequest request) {
     ErrorResponseDto errorDto = ErrorResponseDto.builder()
             .status(HttpStatus.FORBIDDEN.value())
             .error("FORBIDDEN")
             .message("Acesso negado: você não tem permissão para acessar essa rota")
             .path(extractPath(request))
             .timestamp(LocalDateTime.now())
             .build();
     return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorDto);
    }

    @ExceptionHandler(ForbiddenAccessException.class)
    public ResponseEntity<ErrorResponseDto> handleForbiddenAccessException(
            ForbiddenAccessException ex, WebRequest request) {
        ErrorResponseDto errorDto = ErrorResponseDto.builder()
                .status(HttpStatus.FORBIDDEN.value())
                .error("FORBIDDEN_ACCESS")
                .message(ex.getMessage())
                .path(extractPath(request))
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorDto);
    }

    private String extractPath (WebRequest request) {
        return request.getDescription(false)
                .replace("uri=", "");
    }

}