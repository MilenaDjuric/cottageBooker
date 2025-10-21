package com.example.backend.api.repository;

import com.example.backend.api.model.Pricing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PricingRepo extends JpaRepository<Pricing, Long> {
    List<Pricing> findByVikendicaIdOrderByTipPerioda(Long vikendicaId);
    void deleteByVikendicaId(Long vikendicaId);
}

