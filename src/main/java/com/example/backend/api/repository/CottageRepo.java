package com.example.backend.api.repository;

import com.example.backend.api.model.Cottage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CottageRepo extends JpaRepository<Cottage, Long> {
    
    @Query("SELECT c FROM Cottage c WHERE " +
           "(:naziv IS NULL OR LOWER(c.naziv) LIKE LOWER(CONCAT('%', :naziv, '%'))) AND " +
           "(:mesto IS NULL OR LOWER(c.mesto) LIKE LOWER(CONCAT('%', :mesto, '%')))")
    List<Cottage> findByNazivAndMesto(@Param("naziv") String naziv, @Param("mesto") String mesto);
    
    @Query("SELECT COUNT(c) FROM Cottage c")
    Long countTotalCottages();
    
    @Query("SELECT c FROM Cottage c")
    List<Cottage> findAllCottages();
    
    List<Cottage> findByVlasnikId(Long vlasnikId);
}
