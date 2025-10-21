package com.example.backend.api.dto;

import lombok.Data;

@Data
public class CottageSearchDto {
    private String naziv;
    private String mesto;
    private String sortBy; // "naziv" or "mesto"
    private String sortDirection; // "asc" or "desc"
}

