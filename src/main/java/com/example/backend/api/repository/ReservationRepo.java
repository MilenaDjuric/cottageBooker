package com.example.backend.api.repository;

import com.example.backend.api.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepo extends JpaRepository<Reservation, Long> {
    
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.datumRezervacije >= :since")
    Long countReservationsSince(@Param("since") LocalDateTime since);
    
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.datumRezervacije >= :since")
    Long countReservationsLast7Days(@Param("since") LocalDateTime since);
    
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.datumRezervacije >= :since")
    Long countReservationsLast30Days(@Param("since") LocalDateTime since);
    
    List<Reservation> findByVikendicaId(Long vikendicaId);
    
    List<Reservation> findByTuristaId(Long turistaId);
    
    @Query("SELECT r FROM Reservation r WHERE r.vikendicaId = :cottageId AND " +
           "r.status IN ('prihvacena', 'na_cekanju') AND " +
           "((r.datumPocetka <= :endDate AND r.datumKraja >= :startDate))")
    List<Reservation> findConflictingReservations(@Param("cottageId") Long cottageId, 
                                                  @Param("startDate") LocalDate startDate, 
                                                  @Param("endDate") LocalDate endDate);
    
    @Query("SELECT r FROM Reservation r JOIN Cottage c ON r.vikendicaId = c.id WHERE c.vlasnikId = :ownerId")
    List<Reservation> findByOwnerId(@Param("ownerId") Long ownerId);
    
    void deleteByVikendicaId(Long vikendicaId);
}
