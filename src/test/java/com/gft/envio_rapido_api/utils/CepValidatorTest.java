package com.gft.envio_rapido_api.utils;

import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class CepValidatorTest {

    private CepValidator cepValidator;

    @Mock
    private ConstraintValidatorContext context;

    @BeforeEach
    void setUp() {
        cepValidator = new CepValidator();
    }

    @Test
    @DisplayName("Deve validar CEP com 8 dígitos sem formatação")
    void shouldValidateCepWith8DigitsWithoutFormatting() {
        // Act
        boolean result = cepValidator.isValid("12312312", context);

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Deve validar CEP formatado com hífen")
    void shouldValidateFormattedCepWithHyphen() {
        // Act
        boolean result = cepValidator.isValid("12312-312", context);

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Deve validar CEP formatado com ponto")
    void shouldValidateFormattedCepWithDot() {
        // Act
        boolean result = cepValidator.isValid("12.312-312", context);

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Deve validar CEP com espaços")
    void shouldValidateCepWithSpaces() {
        // Act
        boolean result = cepValidator.isValid("12312 312", context);

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Deve invalidar CEP nulo")
    void shouldInvalidateNullOrEmptyCep() {
        // Act
        boolean result = cepValidator.isValid(null, context);

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Deve invalidar CEP com apenas espaços em branco")
    void shouldInvalidateCepWithOnlyWhitespace() {
        // Act
        boolean result = cepValidator.isValid("   ", context);

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Deve invalidar CEP com menos de 8 dígitos")
    void shouldInvalidateCepWithLessThan8Digits() {
        // Act
        boolean result = cepValidator.isValid("123123", context);

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Deve invalidar CEP com mais de 8 dígitos")
    void shouldInvalidateCepWithMoreThan8Digits() {
        // Act
        boolean result = cepValidator.isValid("123123123", context);

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Deve invalidar CEP com letras")
    void shouldInvalidateCepWithLetters() {
        // Act
        boolean result = cepValidator.isValid("abc12312", context);

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Deve invalidar CEP com caracteres especiais inválidos")
    void shouldInvalidateCepWithInvalidSpecialCharacters() {
        // Act
        boolean result = cepValidator.isValid("@#$12312", context);

        // Assert
        assertThat(result).isFalse();
    }
}