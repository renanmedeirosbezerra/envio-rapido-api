package com.gft.envio_rapido_api.rabbitmq;

import com.gft.envio_rapido_api.dto.response.ShippingResponseDto;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RabbitMQProducer {
    @Value("${rabbitmq.exchange.name}")
    private String exchange;

    @Value(("${rabbitmq.routing.key}"))
    private String routingKey;

    private final RabbitTemplate rabbitTemplate;

    private static final Logger log = LoggerFactory.getLogger(RabbitMQProducer.class);

    public void sendMessage(ShippingResponseDto shippingResponseDto){
        rabbitTemplate.convertAndSend(exchange, routingKey, shippingResponseDto);
        log.info("Resposta de cotação de frete enviada");
    }
}
