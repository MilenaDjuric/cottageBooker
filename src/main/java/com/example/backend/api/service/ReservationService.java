package com.example.backend.api.service;

import com.example.backend.api.dto.ReservationRequestDto;
import com.example.backend.api.model.Reservation;
import com.example.backend.api.model.User;
import com.example.backend.api.model.Cottage;
import com.example.backend.api.repository.ReservationRepo;
import com.example.backend.api.repository.UserRepo;
import com.example.backend.api.repository.CottageRepo;
import com.example.backend.api.util.ReservationStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepo reservationRepo;
    private final UserRepo userRepo;
    private final CottageRepo cottageRepo;

    public Reservation createReservation(ReservationRequestDto requestDto, String username) {
        User user = userRepo.findByKorisnickoIme(username);
        if (user == null) {
            throw new RuntimeException("User not found");
        }

        if (requestDto.getStartTime().isBefore(LocalTime.of(14, 0))) {
            throw new IllegalArgumentException("Ulazak u vikendicu je moguć od 14:00h.");
        }
        if (requestDto.getEndTime().isAfter(LocalTime.of(10, 0))) {
            throw new IllegalArgumentException("Izlazak iz vikendice je moguć do 10:00h.");
        }

        Reservation reservation = new Reservation();
        reservation.setVikendicaId(requestDto.getCottageId());
        reservation.setTuristaId(user.getId());
        reservation.setDatumPocetka(requestDto.getStartDate());
        reservation.setVremePocetka(requestDto.getStartTime());
        reservation.setDatumKraja(requestDto.getEndDate());
        reservation.setVremeKraja(requestDto.getEndTime());
        reservation.setBrojOdraslih(requestDto.getAdults());
        reservation.setBrojDece(requestDto.getChildren());
        reservation.setUkupnaCena(requestDto.getTotalPrice());
        reservation.setBrojKartice(requestDto.getCardNumber());
        reservation.setDodatniZahtevi(requestDto.getAdditionalRequirements());
        reservation.setStatus(ReservationStatus.na_cekanju);
        reservation.setKomentarOdbijanja("");
        reservation.setDatumRezervacije(LocalDateTime.now());

        return reservationRepo.save(reservation);
    }

    public List<Reservation> getReservationsByCottageId(Long cottageId) {
        return reservationRepo.findByVikendicaId(cottageId);
    }

    public List<Map<String, Object>> getReservationsByUserId(Long userId) {
        List<Reservation> reservations = reservationRepo.findByTuristaId(userId);
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        
        for (Reservation reservation : reservations) {
            Map<String, Object> reservationData = new HashMap<>();
            reservationData.put("id", reservation.getId());
            reservationData.put("vikendicaId", reservation.getVikendicaId());
            reservationData.put("turistaId", reservation.getTuristaId());
            reservationData.put("datumPocetka", reservation.getDatumPocetka());
            reservationData.put("vremePocetka", reservation.getVremePocetka());
            reservationData.put("datumKraja", reservation.getDatumKraja());
            reservationData.put("vremeKraja", reservation.getVremeKraja());
            reservationData.put("brojOdraslih", reservation.getBrojOdraslih());
            reservationData.put("brojDece", reservation.getBrojDece());
            reservationData.put("ukupnaCena", reservation.getUkupnaCena());
            reservationData.put("brojKartice", reservation.getBrojKartice());
            reservationData.put("dodatniZahtevi", reservation.getDodatniZahtevi());
            reservationData.put("status", reservation.getStatus());
            reservationData.put("komentarOdbijanja", reservation.getKomentarOdbijanja());
            reservationData.put("datumRezervacije", reservation.getDatumRezervacije());
            
            Cottage cottage = cottageRepo.findById(reservation.getVikendicaId()).orElse(null);
            if (cottage != null) {
                reservationData.put("vikendicaNaziv", cottage.getNaziv());
                reservationData.put("vikendicaMesto", cottage.getMesto());
            } else {
                reservationData.put("vikendicaNaziv", "Nepoznata vikendica");
                reservationData.put("vikendicaMesto", "Nepoznato mesto");
            }
            
            result.add(reservationData);
        }
        
        return result;
    }

    public boolean isCottageAvailable(Long cottageId, java.time.LocalDate startDate, java.time.LocalDate endDate) {
        List<Reservation> conflictingReservations = reservationRepo.findConflictingReservations(
            cottageId, startDate, endDate
        );
        return conflictingReservations.isEmpty();
    }

    public Reservation getReservationById(Long reservationId) {
        return reservationRepo.findById(reservationId).orElse(null);
    }

    public void cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepo.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Rezervacija nije pronađena."));
        
        java.time.LocalDate startDate = reservation.getDatumPocetka();
        java.time.LocalDate today = java.time.LocalDate.now();
        
        if (startDate.isBefore(today.plusDays(1))) {
            throw new IllegalArgumentException("Rezervacija se može otkazati najkasnije 1 dan pre početka.");
        }
        
        reservation.setStatus(ReservationStatus.otkazana);
        reservationRepo.save(reservation);
    }

    public List<Reservation> getReservationsByOwnerId(Long ownerId) {
        return reservationRepo.findByOwnerId(ownerId);
    }

    public List<Map<String, Object>> getOwnerReservationsWithDetails(Long ownerId) {
        List<Reservation> reservations = reservationRepo.findByOwnerId(ownerId);
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        
        for (Reservation reservation : reservations) {
            Map<String, Object> reservationData = new HashMap<>();
            reservationData.put("id", reservation.getId());
            reservationData.put("vikendicaId", reservation.getVikendicaId());
            reservationData.put("turistaId", reservation.getTuristaId());
            reservationData.put("datumPocetka", reservation.getDatumPocetka());
            reservationData.put("vremePocetka", reservation.getVremePocetka());
            reservationData.put("datumKraja", reservation.getDatumKraja());
            reservationData.put("vremeKraja", reservation.getVremeKraja());
            reservationData.put("brojOdraslih", reservation.getBrojOdraslih());
            reservationData.put("brojDece", reservation.getBrojDece());
            reservationData.put("ukupnaCena", reservation.getUkupnaCena());
            reservationData.put("brojKartice", reservation.getBrojKartice());
            reservationData.put("dodatniZahtevi", reservation.getDodatniZahtevi());
            reservationData.put("status", reservation.getStatus());
            reservationData.put("komentarOdbijanja", reservation.getKomentarOdbijanja());
            reservationData.put("datumRezervacije", reservation.getDatumRezervacije());
            
            Cottage cottage = cottageRepo.findById(reservation.getVikendicaId()).orElse(null);
            if (cottage != null) {
                reservationData.put("vikendicaNaziv", cottage.getNaziv());
                reservationData.put("vikendicaMesto", cottage.getMesto());
            } else {
                reservationData.put("vikendicaNaziv", "Nepoznata vikendica");
                reservationData.put("vikendicaMesto", "Nepoznato mesto");
            }
            
            User tourist = userRepo.findById(reservation.getTuristaId()).orElse(null);
            if (tourist != null) {
                reservationData.put("turistaIme", tourist.getIme());
                reservationData.put("turistaPrezime", tourist.getPrezime());
                reservationData.put("turistaEmail", tourist.getEmail());
            } else {
                reservationData.put("turistaIme", "Nepoznat");
                reservationData.put("turistaPrezime", "turista");
                reservationData.put("turistaEmail", "");
            }
            
            result.add(reservationData);
        }
        
        return result;
    }

    public void acceptReservation(Long reservationId) {
        Reservation reservation = reservationRepo.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Rezervacija nije pronađena."));
        
        if (reservation.getStatus() != ReservationStatus.na_cekanju) {
            throw new IllegalArgumentException("Samo rezervacije na čekanju mogu biti prihvaćene.");
        }
        
        reservation.setStatus(ReservationStatus.prihvacena);
        reservationRepo.save(reservation);
    }

    public void rejectReservation(Long reservationId, String comment) {
        Reservation reservation = reservationRepo.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Rezervacija nije pronađena."));
        
        if (reservation.getStatus() != ReservationStatus.na_cekanju) {
            throw new IllegalArgumentException("Samo rezervacije na čekanju mogu biti odbijene.");
        }
        
        if (comment == null || comment.trim().isEmpty()) {
            throw new IllegalArgumentException("Komentar je obavezan prilikom odbijanja rezervacije.");
        }
        
        reservation.setStatus(ReservationStatus.odbijena);
        reservation.setKomentarOdbijanja(comment);
        reservationRepo.save(reservation);
    }
}
