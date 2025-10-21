package com.example.backend.api.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import com.example.backend.api.util.ReservationStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "rezervacije")
@Data
@NoArgsConstructor
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "vikendica_id", nullable = false)
    private Long vikendicaId;

    @Column(name = "turista_id", nullable = false)
    private Long turistaId;

    @Column(name = "datum_pocetka", nullable = false)
    private LocalDate datumPocetka;

    @Column(name = "vreme_pocetka", nullable = false)
    private LocalTime vremePocetka;

    @Column(name = "datum_kraja", nullable = false)
    private LocalDate datumKraja;

    @Column(name = "vreme_kraja", nullable = false)
    private LocalTime vremeKraja;

    @Column(name = "broj_odraslih", nullable = false)
    private Integer brojOdraslih;

    @Column(name = "broj_dece", nullable = false)
    private Integer brojDece;

    @Column(name = "ukupna_cena", nullable = false, precision = 10, scale = 2)
    private BigDecimal ukupnaCena;

    @Column(name = "broj_kartice", nullable = false, length = 20)
    private String brojKartice;

    @Column(name = "dodatni_zahtevi", nullable = false, columnDefinition = "TEXT")
    private String dodatniZahtevi;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ReservationStatus status;

    @Column(name = "komentar_odbijanja", nullable = false)
    private String komentarOdbijanja = "";

    @CreationTimestamp
    @Column(name = "datum_rezervacije", nullable = false, updatable = false)
    private LocalDateTime datumRezervacije;
}
