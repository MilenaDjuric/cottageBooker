package com.example.backend.api.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "cenovnik")
@Data
@NoArgsConstructor
public class Pricing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "vikendica_id", nullable = false)
    private Long vikendicaId;

    @Enumerated(EnumType.STRING)
    @Column(name = "tip_perioda", nullable = false)
    private TipPerioda tipPerioda;

    @Column(name = "cena_po_nocenju", nullable = false, precision = 10, scale = 2)
    private java.math.BigDecimal cenaPoNocenju;

    public enum TipPerioda {
        letnji, zimski
    }
}

