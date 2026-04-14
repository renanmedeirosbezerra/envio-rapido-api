package com.gft.envio_rapido_api.models;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public class Envio {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private String nomeRemetente;

    @Column(nullable = false)
    private String endereco;

    @Column(nullable = false)
    private String cepOrigem;

    @Column(nullable = false)
    private String cepDestino;

    @Column(nullable = false)
    private double larguraCaixa;

    @Column(nullable = false)
    private double alturaCaixa;

    @Column(nullable = false)
    private double comprimentoCaixa;

    @Column(nullable = false)
    private double peso;

    @Column(nullable = false)
    private BigDecimal valorPAC;

    @Column(nullable = false)
    private Integer prazoPAC;

    @Column(nullable = false)
    private BigDecimal valorSEDEX;

    @Column(nullable = false)
    private Integer prazoSEDEX;
}
