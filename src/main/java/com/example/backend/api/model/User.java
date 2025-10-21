package com.example.backend.api.model;

import com.example.backend.api.util.Pol;
import com.example.backend.api.util.Status;
import com.example.backend.api.util.TipKorisnika;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "korisnici") // uskladi sa stvarnom tabelom
@Data
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // usklađeno sa JpaRepository<User, Long>

    @Column(name = "korisnicko_ime", nullable = false, unique = true, length = 255)
    private String korisnickoIme;

    @Column(name = "lozinka", nullable = false, length = 255)
    private String lozinka; // lozinka NIJE unique

    @Column(name = "ime", nullable = false, length = 255)
    private String ime;

    @Column(name = "prezime", nullable = false, length = 255)
    private String prezime;

    @Enumerated(EnumType.STRING)
    @Column(name = "pol", nullable = false, length = 50)
    private Pol pol;

    @Column(name = "adresa", nullable = false, length = 50)
    private String adresa;

    @Column(name = "kontakt_telefon", nullable = false, length = 50)
    private String kontaktTelefon;

    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "broj_kartice", length = 50)
    private String brojKartice; // ispravljen tipfeler

    @Enumerated(EnumType.STRING)
    @Column(name = "tip_korisnika", nullable = false, length = 50)
    private TipKorisnika tipKorisnika;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private Status status;

    @CreationTimestamp
    @Column(name = "datum", nullable = false, updatable = false)
    private LocalDateTime datum;
}
