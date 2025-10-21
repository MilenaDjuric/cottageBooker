package com.example.backend.api.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Entity
@Table(name = "vikendice")
@Data
@NoArgsConstructor
public class Cottage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "vlasnik_id", nullable = false)
    private Long vlasnikId;

    @Column(name = "naziv", nullable = false, length = 100)
    private String naziv;

    @Column(name = "mesto", nullable = false, length = 100)
    private String mesto;

    @Column(name = "usluge", nullable = false, columnDefinition = "TEXT")
    private String usluge;

    @Column(name = "telefon", nullable = false, length = 20)
    private String telefon;

    @Column(name = "latitude", nullable = false, precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(name = "longitude", nullable = false, precision = 11, scale = 8)
    private BigDecimal longitude;

    @Column(name = "prosecna_ocena", nullable = false, precision = 3, scale = 2)
    private BigDecimal prosecnaOcena = BigDecimal.ZERO;

    @Column(name = "broj_ocena", nullable = false)
    private Integer brojOcena = 0;

    @Column(name = "blokirano_do", nullable = false)
    private LocalDateTime blokiranoDo;

    @CreationTimestamp
    @Column(name = "datum_kreiranja", nullable = false, updatable = false)
    private LocalDateTime datumKreiranja;

    public void calculateAverageRating(Double averageRating, Long ratingCount) {
        if (averageRating != null) {
            this.prosecnaOcena = BigDecimal.valueOf(averageRating).setScale(2, RoundingMode.HALF_UP);
        } else {
            this.prosecnaOcena = BigDecimal.ZERO;
        }
        this.brojOcena = ratingCount != null ? ratingCount.intValue() : 0;
    }
}
