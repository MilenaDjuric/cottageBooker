package com.example.backend.api.repository;

import com.example.backend.api.model.CottageImages;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CottageImagesRepo extends JpaRepository<CottageImages, Long> {
    List<CottageImages> findByVikendicaIdOrderByRedosled(Long vikendicaId);
    void deleteByVikendicaId(Long vikendicaId);
}

