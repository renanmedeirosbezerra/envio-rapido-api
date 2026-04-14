package com.gft.envio_rapido_api.integration.shippingQuoteClient;

import com.gft.envio_rapido_api.dto.requests.ShippingRequestDto;
import com.gft.envio_rapido_api.exceptions.ExternalCLientIntegrationException;
import com.gft.envio_rapido_api.exceptions.ResourceNotFoundException;
import com.gft.envio_rapido_api.models.Envio;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ShippingClient implements ShippingIntegration{
    private final RestTemplate restTemplate;
    @Value("${shipping.client.token}")
    private String token;
    @Value("${shipping.client.url}")
    private String url;

    @Override
    public Envio calculateQuote(ShippingRequestDto shippingRequestDto) {
        try {
            HttpEntity<ClientShippingRequest> httpEntity = createHttpEntity(shippingRequestDto);
            ResponseEntity<ClientShippingResponse[]> clientResponse = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    httpEntity,
                    ClientShippingResponse[].class
            );
            return createIntegrationResponse(clientResponse);
        } catch (ResourceNotFoundException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ExternalCLientIntegrationException("Erro ao consultar API externa de cotação de frete");
        }
    }

    private HttpEntity<ClientShippingRequest> createHttpEntity(ShippingRequestDto shippingRequestDto) {
        HttpHeaders headers = createHeadersHttpEntity();
        ClientShippingRequest body = createBodyHttpEntity(shippingRequestDto);
        return new HttpEntity<>(body, headers);
    }

    private HttpHeaders createHeadersHttpEntity() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.setBearerAuth(token);
        return headers;
    }

    private ClientShippingRequest createBodyHttpEntity(ShippingRequestDto shippingRequestDto) {
        return ClientShippingRequest.builder()
                .from(ClientShippingRequest.FromTo.builder()
                        .postal_code(shippingRequestDto.cepOrigem())
                        .build())
                .to(ClientShippingRequest.FromTo.builder()
                        .postal_code(shippingRequestDto.cepDestino())
                        .build())
                .pack(ClientShippingRequest.PackageDto.builder()
                        .height(shippingRequestDto.alturaCaixa())
                        .width(shippingRequestDto.larguraCaixa())
                        .length(shippingRequestDto.comprimentoCaixa())
                        .weight(shippingRequestDto.pesoCaixa())
                        .build())
                .build();
    }

    private Envio createIntegrationResponse(ResponseEntity<ClientShippingResponse[]> clientResponse) {
        if(clientResponse.getBody() == null) throw new ResourceNotFoundException("Resposta da API externa de cotação de frete vazia");
        List<ClientShippingResponse> responseEntityBody = Arrays.stream(clientResponse.getBody()).toList();
        ClientShippingResponse pac = findShippingByName(responseEntityBody, "PAC");
        ClientShippingResponse sedex = findShippingByName(responseEntityBody, "SEDEX");
        return IntegrationQuoteFormater.toEnvioQuoted(pac, sedex);
    }

    private ClientShippingResponse findShippingByName(List<ClientShippingResponse> list, String name) {
        return list.stream()
                .filter(r -> name.equalsIgnoreCase(r.name()))
                .findFirst()
                .orElse(null);
    }
}

