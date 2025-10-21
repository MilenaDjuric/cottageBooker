package com.example.backend.api.dto;

import com.example.backend.api.util.Pol;
import com.example.backend.api.util.TipKorisnika;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class UserRegistrationDto {
    private String korisnickoIme;
    private String lozinka;
    private String ime;
    private String prezime;
    private Pol pol;
    private String adresa;
    private String kontaktTelefon;
    private String email;
    private String brojKartice;
    private TipKorisnika tipKorisnika;
    private String profilSlika; // Path to profile picture
}