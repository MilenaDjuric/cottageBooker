package com.example.backend.api.controller;

import com.example.backend.api.model.User;
import com.example.backend.api.model.UserImages;
import com.example.backend.api.repository.UserImagesRepo;
import com.example.backend.api.repository.UserRepo;
import com.example.backend.api.util.TipKorisnika;
import com.example.backend.api.util.Status;
import com.example.backend.api.util.Pol;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@CrossOrigin(origins = "http://localhost:4200/")
@RequestMapping(value = "/api/v1/users")
@Validated
public class UsersController {

    private final UserRepo userRepo;
    private final UserImagesRepo userImagesRepo;

    @Autowired
    public UsersController(UserRepo userRepo, UserImagesRepo userImagesRepo) {
        this.userRepo = userRepo;
        this.userImagesRepo = userImagesRepo;
    }

    @PostMapping("/get")
    public ResponseEntity<UserDetailsResponse> getUser(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        if (username == null || username.isBlank()) return ResponseEntity.badRequest().build();
        User u = userRepo.findByKorisnickoIme(username);
        if (u == null) return ResponseEntity.notFound().build();

        UserDetailsResponse res = new UserDetailsResponse();
        res.setId(u.getId());
        res.setKorisnickoIme(u.getKorisnickoIme() != null ? u.getKorisnickoIme() : "");
        res.setIme(u.getIme() != null ? u.getIme() : "");
        res.setPrezime(u.getPrezime() != null ? u.getPrezime() : "");
        res.setAdresa(u.getAdresa() != null ? u.getAdresa() : "");
        res.setKontaktTelefon(u.getKontaktTelefon() != null ? u.getKontaktTelefon() : "");
        res.setEmail(u.getEmail() != null ? u.getEmail() : "");
        res.setBrojKartice(u.getBrojKartice() != null ? u.getBrojKartice() : "");
        res.setTip(u.getTipKorisnika() != null ? u.getTipKorisnika().name() : null);
        res.setStatus(u.getStatus() != null ? u.getStatus().name() : null);
        res.setPol(u.getPol() != null ? u.getPol().name() : null);
        res.setDatum(u.getDatum());

        userImagesRepo.findByKorisnikId(u.getId()).ifPresent(img -> res.setProfilSlika(img.getPutanja()));
        return ResponseEntity.ok(res);
    }

    @PostMapping("/update-info")
    public ResponseEntity<Void> updateInfo(@RequestBody UpdateInfoRequest req) {
        if (req == null || req.getUsername() == null || req.getUsername().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        User u = userRepo.findByKorisnickoIme(req.getUsername());
        if (u == null) return ResponseEntity.notFound().build();

        if (req.getIme() != null) u.setIme(req.getIme());
        if (req.getPrezime() != null) u.setPrezime(req.getPrezime());
        if (req.getTelefon() != null) u.setKontaktTelefon(req.getTelefon());
        if (req.getAdresa() != null) u.setAdresa(req.getAdresa());
        if (req.getEmail() != null) u.setEmail(req.getEmail());
        if (req.getBrojKartice() != null) u.setBrojKartice(req.getBrojKartice());

        userRepo.save(u);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/update-image")
    public ResponseEntity<Void> updateImage(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String path = body.get("path");
        if (username == null || username.isBlank() || path == null || path.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        User u = userRepo.findByKorisnickoIme(username);
        if (u == null) return ResponseEntity.notFound().build();

        UserImages img = userImagesRepo.findByKorisnikId(u.getId()).orElseGet(UserImages::new);
        img.setKorisnikId(u.getId());
        img.setPutanja(path);
        userImagesRepo.save(img);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/all")
    public ResponseEntity<List<UserDetailsResponse>> getAllUsers() {
        List<User> users = userRepo.findAll();
        List<UserDetailsResponse> response = users.stream().map(this::mapToUserDetailsResponse).collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/pending")
    public ResponseEntity<List<UserDetailsResponse>> getPendingUsers() {
        List<User> users = userRepo.findByStatus(Status.na_cekanju);
        List<UserDetailsResponse> response = users.stream().map(this::mapToUserDetailsResponse).collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/create")
    @Transactional
    public ResponseEntity<?> createUser(@RequestBody CreateUserRequest req) {
        try {
            if (req.getKorisnickoIme() == null || req.getKorisnickoIme().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Korisničko ime je obavezno."));
            }
            if (req.getIme() == null || req.getIme().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Ime je obavezno."));
            }
            if (req.getPrezime() == null || req.getPrezime().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Prezime je obavezno."));
            }
            if (req.getEmail() == null || req.getEmail().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email je obavezan."));
            }
            if (req.getLozinka() == null || req.getLozinka().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Lozinka je obavezna."));
            }

            if (userRepo.findByKorisnickoIme(req.getKorisnickoIme()) != null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Korisničko ime već postoji."));
            }
            
            if (userRepo.findByEmail(req.getEmail()) != null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email adresa već postoji."));
            }

            User user = new User();
            user.setKorisnickoIme(req.getKorisnickoIme());
            user.setLozinka(hashPassword(req.getLozinka()));
            user.setIme(req.getIme());
            user.setPrezime(req.getPrezime());
            user.setEmail(req.getEmail());
            user.setKontaktTelefon(req.getKontaktTelefon());
            user.setAdresa(req.getAdresa());
            user.setBrojKartice(req.getBrojKartice());
            
            try {
                user.setPol(Pol.valueOf(req.getPol().toUpperCase()));
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(Map.of("error", "Neispravna vrednost za pol: " + req.getPol()));
            }
            
            try {
                user.setTipKorisnika(TipKorisnika.valueOf(req.getTipKorisnika()));
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(Map.of("error", "Neispravna vrednost za tip korisnika: " + req.getTipKorisnika()));
            }
            
            try {
                user.setStatus(Status.valueOf(req.getStatus()));
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(Map.of("error", "Neispravna vrednost za status: " + req.getStatus()));
            }

            User savedUser = userRepo.save(user);
            return ResponseEntity.ok(Map.of("success", true, "userId", savedUser.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Greška pri kreiranju korisnika: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody UpdateUserRequest req) {
        try {
            if (req.getKorisnickoIme() == null || req.getKorisnickoIme().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Korisničko ime je obavezno."));
            }
            if (req.getIme() == null || req.getIme().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Ime je obavezno."));
            }
            if (req.getPrezime() == null || req.getPrezime().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Prezime je obavezno."));
            }
            if (req.getEmail() == null || req.getEmail().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email je obavezan."));
            }

            User user = userRepo.findById(id).orElse(null);
            if (user == null) {
                return ResponseEntity.notFound().build();
            }

            if (!user.getKorisnickoIme().equals(req.getKorisnickoIme())) {
                if (userRepo.findByKorisnickoIme(req.getKorisnickoIme()) != null) {
                    return ResponseEntity.badRequest().body(Map.of("error", "Korisničko ime već postoji."));
                }
            }

            if (!user.getEmail().equals(req.getEmail())) {
                if (userRepo.findByEmail(req.getEmail()) != null) {
                    return ResponseEntity.badRequest().body(Map.of("error", "Email adresa već postoji."));
                }
            }

            user.setKorisnickoIme(req.getKorisnickoIme());
            if (req.getLozinka() != null && !req.getLozinka().trim().isEmpty()) {
                user.setLozinka(hashPassword(req.getLozinka()));
            }
            user.setIme(req.getIme());
            user.setPrezime(req.getPrezime());
            user.setEmail(req.getEmail());
            user.setKontaktTelefon(req.getKontaktTelefon());
            user.setAdresa(req.getAdresa());
            user.setBrojKartice(req.getBrojKartice());
            
            try {
                user.setPol(Pol.valueOf(req.getPol().toUpperCase()));
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(Map.of("error", "Neispravna vrednost za pol: " + req.getPol()));
            }
            
            try {
                user.setTipKorisnika(TipKorisnika.valueOf(req.getTipKorisnika()));
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(Map.of("error", "Neispravna vrednost za tip korisnika: " + req.getTipKorisnika()));
            }
            
            try {
                user.setStatus(Status.valueOf(req.getStatus()));
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(Map.of("error", "Neispravna vrednost za status: " + req.getStatus()));
            }

            userRepo.save(user);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Greška pri ažuriranju korisnika: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            User user = userRepo.findById(id).orElse(null);
            if (user == null) {
                return ResponseEntity.notFound().build();
            }

            userImagesRepo.findByKorisnikId(id).ifPresent(userImagesRepo::delete);

            userRepo.delete(user);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Greška pri brisanju korisnika: " + e.getMessage()));
        }
    }

    @PatchMapping("/{id}/status")
    @Transactional
    public ResponseEntity<?> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            String status = body.get("status");
            if (status == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Status je obavezan."));
            }

            User user = userRepo.findById(id).orElse(null);
            if (user == null) {
                return ResponseEntity.notFound().build();
            }

            user.setStatus(Status.valueOf(status));
            userRepo.save(user);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Greška pri ažuriranju statusa: " + e.getMessage()));
        }
    }

    @PostMapping("/{id}/approve")
    @Transactional
    public ResponseEntity<?> approveUser(@PathVariable Long id) {
        try {
            User user = userRepo.findById(id).orElse(null);
            if (user == null) {
                return ResponseEntity.notFound().build();
            }

            user.setStatus(Status.aktivan);
            userRepo.save(user);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Greška pri odobravanju korisnika: " + e.getMessage()));
        }
    }

    @PostMapping("/{id}/reject")
    @Transactional
    public ResponseEntity<?> rejectUser(@PathVariable Long id) {
        try {
            User user = userRepo.findById(id).orElse(null);
            if (user == null) {
                return ResponseEntity.notFound().build();
            }

            user.setStatus(Status.neaktivan);
            userRepo.save(user);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Greška pri odbijanju korisnika: " + e.getMessage()));
        }
    }

    private UserDetailsResponse mapToUserDetailsResponse(User user) {
        UserDetailsResponse response = new UserDetailsResponse();
        response.setId(user.getId());
        response.setKorisnickoIme(user.getKorisnickoIme() != null ? user.getKorisnickoIme() : "");
        response.setIme(user.getIme() != null ? user.getIme() : "");
        response.setPrezime(user.getPrezime() != null ? user.getPrezime() : "");
        response.setAdresa(user.getAdresa() != null ? user.getAdresa() : "");
        response.setKontaktTelefon(user.getKontaktTelefon() != null ? user.getKontaktTelefon() : "");
        response.setEmail(user.getEmail() != null ? user.getEmail() : "");
        response.setBrojKartice(user.getBrojKartice() != null ? user.getBrojKartice() : "");
        response.setTip(user.getTipKorisnika() != null ? user.getTipKorisnika().name() : null);
        response.setStatus(user.getStatus() != null ? user.getStatus().name() : null);
        response.setPol(user.getPol() != null ? user.getPol().name() : null);
        response.setDatum(user.getDatum());

        userImagesRepo.findByKorisnikId(user.getId()).ifPresent(img -> response.setProfilSlika(img.getPutanja()));
        return response;
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    @Data
    public static class UpdateInfoRequest {
        private String username;
        private String ime;
        private String prezime;
        private String telefon;
        private String adresa;
        private String email;
        private String brojKartice;
    }

    @Data
    public static class UserDetailsResponse {
        private Long id;
        private String korisnickoIme;
        private String ime;
        private String prezime;
        private String adresa;
        private String kontaktTelefon;
        private String email;
        private String brojKartice;
        private String tip;
        private String status;
        private String pol;
        private String profilSlika;
        private java.time.LocalDateTime datum;
    }

    @Data
    public static class CreateUserRequest {
        private String korisnickoIme;
        private String lozinka;
        private String ime;
        private String prezime;
        private String email;
        private String kontaktTelefon;
        private String adresa;
        private String brojKartice;
        private String pol;
        private String tipKorisnika;
        private String status;
    }

    @Data
    public static class UpdateUserRequest {
        private String korisnickoIme;
        private String lozinka;
        private String ime;
        private String prezime;
        private String email;
        private String kontaktTelefon;
        private String adresa;
        private String brojKartice;
        private String pol;
        private String tipKorisnika;
        private String status;
    }
}



