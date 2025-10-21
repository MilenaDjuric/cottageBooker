package com.example.backend.api.repository;

import com.example.backend.api.model.User;
import com.example.backend.api.util.TipKorisnika;
import com.example.backend.api.util.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepo extends JpaRepository<User, Long> {

    User findByKorisnickoIme(String korisnickoIme);
    User findByEmail(String email);
    boolean existsByKorisnickoIme(String korisnickoIme);
    boolean existsByEmail(String email);
    Long countByTipKorisnika(TipKorisnika tipKorisnika);
    List<User> findByStatus(Status status);

}
