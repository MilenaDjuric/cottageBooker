package com.example.backend.api.controller;

import com.example.backend.api.dto.ReservationRequestDto;
import com.example.backend.api.model.Reservation;
import com.example.backend.api.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "http://localhost:4200/")
@RequestMapping(value = "/api/v1/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping("/create")
    public ResponseEntity<?> createReservation(@RequestBody ReservationRequestDto requestDto) {
        try {
            String username = requestDto.getUsername();
            if (username == null || username.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "Greška pri kreiranju rezervacije",
                    "message", "Korisnik nije prijavljen"
                ));
            }
            
            boolean isAvailable = reservationService.isCottageAvailable(
                requestDto.getCottageId(), 
                requestDto.getStartDate(), 
                requestDto.getEndDate()
            );
            
            if (!isAvailable) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "Vikendica nije dostupna za izabrane datume",
                    "message", "Molimo izaberite druge datume ili kontaktirajte vlasnika za više informacija"
                ));
            }
            
            Reservation reservation = reservationService.createReservation(requestDto, username);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Rezervacija je uspešno poslata! Čeka se odobrenje vlasnika vikendice.",
                "reservationId", reservation.getId()
            ));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Greška pri kreiranju rezervacije",
                "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/cottage/{cottageId}")
    public ResponseEntity<List<Reservation>> getCottageReservations(@PathVariable Long cottageId) {
        List<Reservation> reservations = reservationService.getReservationsByCottageId(cottageId);
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Map<String, Object>>> getUserReservations(@PathVariable Long userId) {
        List<Map<String, Object>> reservations = reservationService.getReservationsByUserId(userId);
        return ResponseEntity.ok(reservations);
    }

    @PostMapping("/{reservationId}/cancel")
    public ResponseEntity<?> cancelReservation(@PathVariable Long reservationId) {
        try {
            reservationService.cancelReservation(reservationId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Rezervacija je uspešno otkazana."
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Greška pri otkazivanju rezervacije",
                "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/{reservationId}")
    public ResponseEntity<Reservation> getReservationById(@PathVariable Long reservationId) {
        Reservation reservation = reservationService.getReservationById(reservationId);
        if (reservation != null) {
            return ResponseEntity.ok(reservation);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/availability/{cottageId}")
    public ResponseEntity<Map<String, Object>> checkAvailability(
            @PathVariable Long cottageId,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        
        try {
            System.out.println("Checking availability for cottage: " + cottageId + 
                             ", start: " + startDate + ", end: " + endDate);
            
            java.time.LocalDate start = java.time.LocalDate.parse(startDate);
            java.time.LocalDate end = java.time.LocalDate.parse(endDate);
            
            boolean isAvailable = reservationService.isCottageAvailable(cottageId, start, end);
            
            System.out.println("Availability result: " + isAvailable);
            
            return ResponseEntity.ok(Map.of(
                "available", isAvailable,
                "message", isAvailable ? "Vikendica je dostupna" : "Vikendica nije dostupna za izabrane datume"
            ));
            
        } catch (Exception e) {
            System.err.println("Error checking availability: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Greška pri proveri dostupnosti",
                "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<Map<String, Object>>> getOwnerReservations(@PathVariable Long ownerId) {
        List<Map<String, Object>> reservations = reservationService.getOwnerReservationsWithDetails(ownerId);
        return ResponseEntity.ok(reservations);
    }

    @PostMapping("/{reservationId}/accept")
    public ResponseEntity<?> acceptReservation(@PathVariable Long reservationId) {
        try {
            reservationService.acceptReservation(reservationId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Rezervacija je uspešno prihvaćena."
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Greška pri prihvatanju rezervacije",
                "message", e.getMessage()
            ));
        }
    }

    @PostMapping("/{reservationId}/reject")
    public ResponseEntity<?> rejectReservation(@PathVariable Long reservationId, @RequestBody Map<String, String> body) {
        try {
            String comment = body.get("comment");
            if (comment == null || comment.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "Greška pri odbijanju rezervacije",
                    "message", "Komentar je obavezan prilikom odbijanja rezervacije"
                ));
            }
            
            reservationService.rejectReservation(reservationId, comment);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Rezervacija je uspešno odbijena."
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Greška pri odbijanju rezervacije",
                "message", e.getMessage()
            ));
        }
    }
}
