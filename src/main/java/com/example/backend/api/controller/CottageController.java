package com.example.backend.api.controller;

import com.example.backend.api.dto.CottageSearchDto;
import com.example.backend.api.dto.RatingDto;
import com.example.backend.api.dto.StatisticsDto;
import com.example.backend.api.model.Cottage;
import com.example.backend.api.model.Pricing;
import com.example.backend.api.service.CottageService;
import com.example.backend.api.service.RatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "http://localhost:4200/")
@RequestMapping(value = "/api/v1/cottages")
public class CottageController {

    private final CottageService cottageService;
    private final RatingService ratingService;

    @Autowired
    public CottageController(CottageService cottageService, RatingService ratingService) {
        this.cottageService = cottageService;
        this.ratingService = ratingService;
    }

    @GetMapping("/statistics")
    public ResponseEntity<StatisticsDto> getStatistics() {
        StatisticsDto statistics = cottageService.getStatistics();
        return ResponseEntity.ok(statistics);
    }

    @PostMapping("/search")
    public ResponseEntity<List<Cottage>> searchCottages(@RequestBody CottageSearchDto searchDto) {
        List<Cottage> cottages = cottageService.searchCottages(searchDto);
        return ResponseEntity.ok(cottages);
    }

    @GetMapping
    public ResponseEntity<List<Cottage>> getAllCottages() {
        CottageSearchDto emptySearch = new CottageSearchDto();
        List<Cottage> cottages = cottageService.searchCottages(emptySearch);
        return ResponseEntity.ok(cottages);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cottage> getCottageById(@PathVariable Long id) {
        Cottage cottage = cottageService.getCottageById(id);
        if (cottage != null) {
            return ResponseEntity.ok(cottage);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}/ratings")
    public ResponseEntity<List<RatingDto>> getCottageRatings(@PathVariable Long id) {
        List<RatingDto> ratings = ratingService.getRatingsByCottageId(id);
        return ResponseEntity.ok(ratings);
    }

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<Cottage>> getOwnerCottages(@PathVariable Long ownerId) {
        List<Cottage> cottages = cottageService.getCottagesByOwnerId(ownerId);
        return ResponseEntity.ok(cottages);
    }

    @GetMapping("/{id}/images")
    public ResponseEntity<List<com.example.backend.api.model.CottageImages>> getCottageImages(@PathVariable Long id) {
        List<com.example.backend.api.model.CottageImages> images = cottageService.getCottageImages(id);
        return ResponseEntity.ok(images);
    }

    @GetMapping("/{id}/pricing")
    public ResponseEntity<List<Pricing>> getCottagePricing(@PathVariable Long id) {
        List<Pricing> pricing = cottageService.getCottagePricing(id);
        return ResponseEntity.ok(pricing);
    }

    @PostMapping("/create")
    public ResponseEntity<?> createCottage(@RequestParam("naziv") String naziv,
                                         @RequestParam("mesto") String mesto,
                                         @RequestParam("usluge") String usluge,
                                         @RequestParam("telefon") String telefon,
                                         @RequestParam("latitude") Double latitude,
                                         @RequestParam("longitude") Double longitude,
                                         @RequestParam("vlasnikId") Long vlasnikId,
                                         @RequestParam(value = "imagePaths", required = false) List<String> imagePaths) {
        try {
            Cottage cottage = cottageService.createCottage(naziv, mesto, usluge, 
                                                         telefon, latitude, longitude, vlasnikId, imagePaths);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Vikendica je uspešno kreirana.",
                "cottageId", cottage.getId()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Greška pri kreiranju vikendice",
                "message", e.getMessage()
            ));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCottage(@PathVariable Long id,
                                         @RequestParam("naziv") String naziv,
                                         @RequestParam("mesto") String mesto,
                                         @RequestParam("usluge") String usluge,
                                         @RequestParam("telefon") String telefon,
                                         @RequestParam("latitude") Double latitude,
                                         @RequestParam("longitude") Double longitude,
                                         @RequestParam(value = "imagePaths", required = false) List<String> imagePaths) {
        try {
            Cottage cottage = cottageService.updateCottage(id, naziv, mesto, usluge, 
                                                         telefon, latitude, longitude, imagePaths);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Vikendica je uspešno ažurirana.",
                "cottageId", cottage.getId()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Greška pri ažuriranju vikendice",
                "message", e.getMessage()
            ));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCottage(@PathVariable Long id) {
        try {
            cottageService.deleteCottage(id);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Vikendica je uspešno obrisana."
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Greška pri brisanju vikendice",
                "message", e.getMessage()
            ));
        }
    }
}
