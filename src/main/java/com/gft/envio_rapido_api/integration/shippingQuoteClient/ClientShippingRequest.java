package com.gft.envio_rapido_api.integration.shippingQuoteClient;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

@Builder
public record ClientShippingRequest(
            FromTo from,
            FromTo to,
            @JsonProperty("package") PackageDto pack
    ) {
        @Builder
        public record FromTo(
                String postal_code
        ) {}
        @Builder
        public record PackageDto(
                double height,
                double width,
                double length,
                double weight
        ) {}

}
