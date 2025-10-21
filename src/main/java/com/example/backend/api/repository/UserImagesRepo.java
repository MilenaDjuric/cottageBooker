package com.example.backend.api.repository;

import com.example.backend.api.model.UserImages;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserImagesRepo extends JpaRepository<UserImages, Long> {
  Optional<UserImages> findByKorisnikId(Long korisnikId);
  boolean existsByKorisnikId(Long korisnikId);
}
