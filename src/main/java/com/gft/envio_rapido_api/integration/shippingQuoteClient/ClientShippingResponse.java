package com.gft.envio_rapido_api.integration.shippingQuoteClient;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

@Builder
public record ClientShippingResponse(
        Long id,
        String name,
        BigDecimal price,
        BigDecimal custom_price,
        String discount,
        String currency,
        Integer delivery_time,
        DeliveryRange delivery_range,
        Integer custom_delivery_time,
        DeliveryRange custom_delivery_range,
        List<PackageDto> packages,
        AdditionalServices additional_services,
        Additional additional,
        Company company,
        String error
) {
    public record DeliveryRange(Integer min, Integer max) {}

    public record PackageDto(
            String price,
            String discount,
            String format,
            String weight,
            String insurance_value,
            Dimensions dimensions
    ) {}

    public record Dimensions(Integer height, Integer width, Integer length) {}

    public record AdditionalServices(
            boolean receipt,
            boolean own_hand,
            boolean collect
    ) {}

    public record Additional(Additional unit) {
        public record Unit(BigDecimal price, Integer delivery) {}
    }

    public record Company(Long id, String name, String picture) {}
}

