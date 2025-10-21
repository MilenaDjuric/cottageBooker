package com.example.backend.api.dto;

import lombok.Data;

@Data
public class StatisticsDto {
    private Long totalCottages;
    private Long totalOwners;
    private Long totalTourists;
    private Long reservationsLast24Hours;
    private Long reservationsLast7Days;
    private Long reservationsLast30Days;
}

