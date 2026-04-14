package com.gft.envio_rapido_api.rabbitmq;

import com.gft.envio_rapido_api.dto.response.ShippingResponseDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class RabbitMQConsumer {
    private static final Logger log = LoggerFactory.getLogger(RabbitMQConsumer.class);

    @RabbitListener(queues = {"${rabbitmq.queue.name}"})
    public void consume(ShippingResponseDto shippingResponseDto) {
        try{
            log.info(String.format("""
                            \nResposta de cotação de frete recebida:
                            Remetente: %s
                            CEP Origem: %s
                            CEP Destino: %s
                            Frete:
                                - Valor PAC: %s
                                - Prazo PAC: %s
                                - Valor SEDEX: %s
                                - Prazo SEDEX: %s
                            Mensagem: %s
                            """,
                    shippingResponseDto.nomeRemetente(),
                    shippingResponseDto.cepOrigem(),
                    shippingResponseDto.cepDestino(),
                    shippingResponseDto.frete().valorPAC(),
                    shippingResponseDto.frete().prazoPAC(),
                    shippingResponseDto.frete().valorSEDEX(),
                    shippingResponseDto.frete().prazoSEDEX(),
                    shippingResponseDto.mensagem()
            ));
        } catch (Exception ex){
            log.error("Erro ao desserializar mensagem de cotação de frete.");
        }

    }
}
