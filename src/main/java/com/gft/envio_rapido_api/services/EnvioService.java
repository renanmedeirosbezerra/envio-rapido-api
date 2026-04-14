package com.gft.envio_rapido_api.services;

import com.gft.envio_rapido_api.dto.requests.ShippingRequestDto;
import com.gft.envio_rapido_api.dto.response.FindQuoteResponseDto;
import com.gft.envio_rapido_api.dto.response.ShippingResponseDto;
import com.gft.envio_rapido_api.exceptions.ForbiddenAccessException;
import com.gft.envio_rapido_api.exceptions.ResourceNotFoundException;
import com.gft.envio_rapido_api.integration.cepValidationClient.CepValidationIntegration;
import com.gft.envio_rapido_api.integration.shippingQuoteClient.ShippingIntegration;
import com.gft.envio_rapido_api.mappers.EnvioMapper;
import com.gft.envio_rapido_api.models.Envio;
import com.gft.envio_rapido_api.models.User;
import com.gft.envio_rapido_api.rabbitmq.RabbitMQProducer;
import com.gft.envio_rapido_api.repositories.EnvioRepository;
import com.gft.envio_rapido_api.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EnvioService {
    private final ShippingIntegration shippingIntegration;
    private final CepValidationIntegration cepValidationIntegration;
    private final UserRepository userRepository;
    private final EnvioRepository envioRepository;
    private final RabbitMQProducer producer;
    private final Logger log = LoggerFactory.getLogger(EnvioService.class);

    public ShippingResponseDto calculateShippingQuote(JwtAuthenticationToken token, ShippingRequestDto shippingRequestDto) {
        User user = userRepository.findById(UUID.fromString(token.getName())).orElseThrow(
                () -> new ResourceNotFoundException("Usuário não encontrado"));
        cepValidationIntegration.isCepValid(shippingRequestDto);
        Envio envioQuoted = shippingIntegration.calculateQuote(shippingRequestDto);
        Envio envioFormated = EnvioMapper.toEntity(shippingRequestDto, user, envioQuoted);
        Envio envioSaved = envioRepository.save(envioFormated);
        ShippingResponseDto envioDto = EnvioMapper.toDto(envioSaved);
        try{
            producer.sendMessage(envioDto);
        }catch (Exception ex){
            log.error("Erro ao publicar mensagem de cotação de frete.");
        }
        return envioDto;
    }

    public ShippingResponseDto findShippingQuoteById(UUID id) {
        Envio envio = envioRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Cotação de frete não encontrada"));
        return EnvioMapper.toDto(envio);
    }

    public List<FindQuoteResponseDto> findAllShippingQuotesByUser(JwtAuthenticationToken token) {
        User user = userRepository.findById(UUID.fromString(token.getName())).orElseThrow(
                () -> new ResourceNotFoundException("Usuário não encontrado"));
        return user.getEnvios().stream().map(EnvioMapper::toDtoWithId).toList();
    }

    public List<FindQuoteResponseDto> findAllShippingQuotes() {
        List<Envio> enviosList = envioRepository.findAll();
        return enviosList.stream().map(EnvioMapper::toDtoWithId).toList();
    }

    public ShippingResponseDto updateShippingQuote(UUID id, ShippingRequestDto shippingRequestDto) {
        Envio envio = envioRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Cotação de frete não encontrada"));
        cepValidationIntegration.isCepValid(shippingRequestDto);
        Envio envioQuoted = shippingIntegration.calculateQuote(shippingRequestDto);
        Envio envioFormated = EnvioMapper.toEntity(shippingRequestDto, envioQuoted, envio);
        Envio envioSaved = envioRepository.save(envioFormated);
        return EnvioMapper.toDto(envioSaved);
    }



    public void deleteShippingById(UUID id, JwtAuthenticationToken token) {
        UUID idToken = UUID.fromString(token.getName());
        String scopesToken = (String) token.getTokenAttributes().get("scope");
        Envio envio = envioRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Cotação de frete não encontrada"));
        if(envio.getUser().getId().equals(idToken) || scopesToken.contains("ROLE_ADMIN")) {
            envioRepository.delete(envio);
        }else{
            throw new ForbiddenAccessException("Usuário não tem autorização para realizar esta ação");
        }
    }
}