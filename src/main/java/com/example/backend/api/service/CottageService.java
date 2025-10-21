package com.example.backend.api.service;

import com.example.backend.api.dto.CottageSearchDto;
import com.example.backend.api.dto.StatisticsDto;
import com.example.backend.api.model.Cottage;
import com.example.backend.api.model.CottageImages;
import com.example.backend.api.model.Pricing;
import com.example.backend.api.model.User;
import com.example.backend.api.repository.CottageRepo;
import com.example.backend.api.repository.CottageImagesRepo;
import com.example.backend.api.repository.PricingRepo;
import com.example.backend.api.repository.RatingRepo;
import com.example.backend.api.repository.ReservationRepo;
import com.example.backend.api.repository.UserRepo;
import com.example.backend.api.util.TipKorisnika;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CottageService {

    private final CottageRepo cottageRepo;
    private final CottageImagesRepo cottageImagesRepo;
    private final PricingRepo pricingRepo;
    private final RatingRepo ratingRepo;
    private final UserRepo userRepo;
    private final ReservationRepo reservationRepo;

    public StatisticsDto getStatistics() {
        StatisticsDto stats = new StatisticsDto();
        
        stats.setTotalCottages(cottageRepo.countTotalCottages());
        
        stats.setTotalOwners(userRepo.countByTipKorisnika(TipKorisnika.vlasnik));
        
        stats.setTotalTourists(userRepo.countByTipKorisnika(TipKorisnika.turista));
        LocalDateTime now = LocalDateTime.now();
        stats.setReservationsLast24Hours(reservationRepo.countReservationsSince(now.minusHours(24)));
        stats.setReservationsLast7Days(reservationRepo.countReservationsSince(now.minusDays(7)));
        stats.setReservationsLast30Days(reservationRepo.countReservationsSince(now.minusDays(30)));
        
        return stats;
    }

    public List<Cottage> searchCottages(CottageSearchDto searchDto) {
        String naziv = (searchDto.getNaziv() != null && !searchDto.getNaziv().trim().isEmpty()) 
                      ? searchDto.getNaziv().trim() : null;
        String mesto = (searchDto.getMesto() != null && !searchDto.getMesto().trim().isEmpty()) 
                      ? searchDto.getMesto().trim() : null;
        
        List<Cottage> cottages = cottageRepo.findByNazivAndMesto(naziv, mesto);
        
        for (Cottage cottage : cottages) {
            Double averageRating = ratingRepo.getAverageRatingByVikendicaId(cottage.getId());
            Long ratingCount = ratingRepo.getRatingCountByVikendicaId(cottage.getId());
            cottage.calculateAverageRating(averageRating, ratingCount);
        }
        
        if (searchDto.getSortBy() != null && !searchDto.getSortBy().trim().isEmpty()) {
            String sortBy = searchDto.getSortBy().trim();
            String sortDirection = searchDto.getSortDirection() != null ? searchDto.getSortDirection().trim() : "asc";
            
            boolean ascending = "asc".equalsIgnoreCase(sortDirection);
            
            cottages.sort((c1, c2) -> {
                int result = 0;
                switch (sortBy.toLowerCase()) {
                    case "naziv":
                        result = c1.getNaziv().compareToIgnoreCase(c2.getNaziv());
                        break;
                    case "mesto":
                        result = c1.getMesto().compareToIgnoreCase(c2.getMesto());
                        break;
                    default:
                        return 0;
                }
                return ascending ? result : -result;
            });
        }
        
        return cottages;
    }
    
    public Cottage getCottageById(Long id) {
        Cottage cottage = cottageRepo.findById(id).orElse(null);
        if (cottage != null) {
            Double averageRating = ratingRepo.getAverageRatingByVikendicaId(cottage.getId());
            Long ratingCount = ratingRepo.getRatingCountByVikendicaId(cottage.getId());
            cottage.calculateAverageRating(averageRating, ratingCount);
        }
        return cottage;
    }

    public List<Cottage> getCottagesByOwnerId(Long ownerId) {
        List<Cottage> cottages = cottageRepo.findByVlasnikId(ownerId);
        for (Cottage cottage : cottages) {
            List<CottageImages> images = cottageImagesRepo.findByVikendicaIdOrderByRedosled(cottage.getId());
        }
        return cottages;
    }

    public List<CottageImages> getCottageImages(Long cottageId) {
        return cottageImagesRepo.findByVikendicaIdOrderByRedosled(cottageId);
    }

    public List<Pricing> getCottagePricing(Long cottageId) {
        return pricingRepo.findByVikendicaIdOrderByTipPerioda(cottageId);
    }

    @Transactional
    public Cottage createCottage(String naziv, String mesto, String usluge,
                                String telefon, Double latitude, Double longitude, Long vlasnikId,
                                List<String> imagePaths) {
        Cottage cottage = new Cottage();
        cottage.setVlasnikId(vlasnikId);
        cottage.setNaziv(naziv);
        cottage.setMesto(mesto);
        cottage.setUsluge(usluge);
        cottage.setTelefon(telefon);
        cottage.setLatitude(java.math.BigDecimal.valueOf(latitude));
        cottage.setLongitude(java.math.BigDecimal.valueOf(longitude));
        cottage.setProsecnaOcena(java.math.BigDecimal.ZERO);
        cottage.setBrojOcena(0);
        cottage.setBlokiranoDo(java.time.LocalDateTime.now().plusDays(30));
        
        Cottage savedCottage = cottageRepo.save(cottage);
        
        if (imagePaths != null && !imagePaths.isEmpty()) {
            saveCottageImagePaths(savedCottage.getId(), imagePaths);
        }
        
        return savedCottage;
    }

    @Transactional
    public Cottage updateCottage(Long id, String naziv, String mesto, String usluge,
                               String telefon, Double latitude, Double longitude,
                               List<String> imagePaths) {
        Cottage cottage = cottageRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Vikendica nije pronađena."));
        
        cottage.setNaziv(naziv);
        cottage.setMesto(mesto);
        cottage.setUsluge(usluge);
        cottage.setTelefon(telefon);
        cottage.setLatitude(java.math.BigDecimal.valueOf(latitude));
        cottage.setLongitude(java.math.BigDecimal.valueOf(longitude));
        
        Cottage savedCottage = cottageRepo.save(cottage);
        
        if (imagePaths != null && !imagePaths.isEmpty()) {
            cottageImagesRepo.deleteByVikendicaId(id);
            saveCottageImagePaths(id, imagePaths);
        }
        
        return savedCottage;
    }

    @Transactional
    public void deleteCottage(Long id) {
        Cottage cottage = cottageRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Vikendica nije pronađena."));
        
        cottageImagesRepo.deleteByVikendicaId(id);
        pricingRepo.deleteByVikendicaId(id);
        ratingRepo.deleteByVikendicaId(id);
        reservationRepo.deleteByVikendicaId(id);
        
        cottageRepo.delete(cottage);
    }

    private void saveCottageImagePaths(Long cottageId, List<String> imagePaths) {
        for (int i = 0; i < imagePaths.size(); i++) {
            String imagePath = imagePaths.get(i);
            if (imagePath != null && !imagePath.trim().isEmpty()) {
                CottageImages cottageImage = new CottageImages();
                cottageImage.setVikendicaId(cottageId);
                cottageImage.setPutanja(imagePath);
                cottageImage.setRedosled(i);
                cottageImagesRepo.save(cottageImage);
            }
        }
    }
}
