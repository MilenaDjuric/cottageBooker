package com.example.backend.api.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "ocene_komentari")
@Data
@NoArgsConstructor
public class Rating {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "rezervacija_id", nullable = false, unique = true)
    private Long rezervacijaId;

    @Column(name = "turista_id", nullable = false)
    private Long turistaId;

    @Column(name = "vikendica_id", nullable = false)
    private Long vikendicaId;

    @Column(name = "ocena", nullable = false)
    private Integer ocena;

    @Column(name = "komentar", nullable = false, columnDefinition = "TEXT")
    private String komentar;

    @CreationTimestamp
    @Column(name = "datum_kreiranja", nullable = false, updatable = false)
    private LocalDateTime datumKreiranja;
}

