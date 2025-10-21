package com.example.backend.api.repository;

import com.example.backend.api.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RatingRepo extends JpaRepository<Rating, Long> {
    
    List<Rating> findByVikendicaId(Long vikendicaId);
    
    @Query("SELECT AVG(r.ocena) FROM Rating r WHERE r.vikendicaId = :vikendicaId")
    Double getAverageRatingByVikendicaId(@Param("vikendicaId") Long vikendicaId);
    
    @Query("SELECT COUNT(r) FROM Rating r WHERE r.vikendicaId = :vikendicaId")
    Long getRatingCountByVikendicaId(@Param("vikendicaId") Long vikendicaId);
    
    @Query("SELECT r FROM Rating r WHERE r.vikendicaId = :vikendicaId ORDER BY r.datumKreiranja DESC")
    List<Rating> findByVikendicaIdOrderByDatumKreiranjaDesc(@Param("vikendicaId") Long vikendicaId);
    
    void deleteByVikendicaId(Long vikendicaId);
}

