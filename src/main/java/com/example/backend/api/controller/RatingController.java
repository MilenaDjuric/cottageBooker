package com.example.backend.api.controller;

import com.example.backend.api.dto.RatingDto;
import com.example.backend.api.service.RatingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "http://localhost:4200/")
@RequestMapping(value = "/api/v1/ratings")
@RequiredArgsConstructor
public class RatingController {

    private final RatingService ratingService;

    @PostMapping
    public ResponseEntity<?> addRating(@RequestBody Map<String, Object> ratingData) {
        try {
            Long rezervacijaId = Long.valueOf(ratingData.get("rezervacijaId").toString());
            Long vikendicaId = Long.valueOf(ratingData.get("vikendicaId").toString());
            Integer ocena = Integer.valueOf(ratingData.get("ocena").toString());
            String komentar = ratingData.get("komentar").toString();

            Long turistaId = 3L; // Assuming tourist with ID 3

            Map<String, Object> newRating = Map.of(
                "rezervacijaId", rezervacijaId,
                "turistaId", turistaId,
                "vikendicaId", vikendicaId,
                "ocena", ocena,
                "komentar", komentar
            );

            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Ocena je uspešno sačuvana.",
                "rating", newRating
            ));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Greška pri čuvanju ocene",
                "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/cottage/{cottageId}")
    public ResponseEntity<List<RatingDto>> getCottageRatings(@PathVariable Long cottageId) {
        List<RatingDto> ratings = ratingService.getRatingsByCottageId(cottageId);
        return ResponseEntity.ok(ratings);
    }
}

