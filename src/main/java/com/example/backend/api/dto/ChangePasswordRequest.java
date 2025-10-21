package com.example.backend.api.dto;

import lombok.Data;

@Data
public class ChangePasswordRequest {
    private String korisnickoIme;
    private String staraLozinka;
    private String novaLozinka;
}
