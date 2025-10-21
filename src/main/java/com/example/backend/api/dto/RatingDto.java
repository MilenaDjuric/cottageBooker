package com.example.backend.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RatingDto {
    private Long id;
    private Long rezervacijaId;
    private Long turistaId;
    private String turistaIme;
    private String turistaPrezime;
    private Long vikendicaId;
    private Integer ocena;
    private String komentar;
    private LocalDateTime datumKreiranja;
}
