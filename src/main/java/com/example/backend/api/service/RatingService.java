package com.example.backend.api.service;

import com.example.backend.api.dto.RatingDto;
import com.example.backend.api.model.Rating;
import com.example.backend.api.model.User;
import com.example.backend.api.repository.RatingRepo;
import com.example.backend.api.repository.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RatingService {

    private final RatingRepo ratingRepo;
    private final UserRepo userRepo;

    public List<RatingDto> getRatingsByCottageId(Long cottageId) {
        List<Rating> ratings = ratingRepo.findByVikendicaIdOrderByDatumKreiranjaDesc(cottageId);
        
        return ratings.stream().map(rating -> {
            User user = userRepo.findById(rating.getTuristaId()).orElse(null);
            RatingDto dto = new RatingDto();
            dto.setId(rating.getId());
            dto.setRezervacijaId(rating.getRezervacijaId());
            dto.setTuristaId(rating.getTuristaId());
            dto.setTuristaIme(user != null ? user.getIme() : "Unknown");
            dto.setTuristaPrezime(user != null ? user.getPrezime() : "User");
            dto.setVikendicaId(rating.getVikendicaId());
            dto.setOcena(rating.getOcena());
            dto.setKomentar(rating.getKomentar());
            dto.setDatumKreiranja(rating.getDatumKreiranja());
            return dto;
        }).collect(Collectors.toList());
    }
}
