package com.example.backend.api.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ReservationRequestDto {
    private Long cottageId;
    private LocalDate startDate;
    private LocalTime startTime;
    private LocalDate endDate;
    private LocalTime endTime;
    private Integer adults;
    private Integer children;
    private String cardNumber;
    private String additionalRequirements;
    private BigDecimal totalPrice;
    private Integer numberOfNights;
    private String username; // Add username field
}
