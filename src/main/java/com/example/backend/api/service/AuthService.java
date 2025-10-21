package com.example.backend.api.service;

import com.example.backend.api.dto.ChangePasswordRequest;
import com.example.backend.api.dto.UserRegistrationDto;
import com.example.backend.api.model.User;
import com.example.backend.api.model.UserImages;
import com.example.backend.api.repository.UserRepo;
import com.example.backend.api.repository.UserImagesRepo;
import com.example.backend.api.util.Status;
import com.example.backend.api.util.TipKorisnika;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepo userRepo;
    private final UserImagesRepo userImagesRepo;

    private static final Pattern PASS_PATTERN = Pattern.compile(
            "^(?=^[A-Za-z][A-Za-z\\d\\W]{5,9}$)(?=(?:.*[a-z]){3,})(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).*$"
    );

    private static final Pattern DINERS     = Pattern.compile("^(300|301|302|303|36|38)\\d{12}$");
    private static final Pattern MASTERCARD = Pattern.compile("^(51|52|53|54|55)\\d{14}$");
    private static final Pattern VISA       = Pattern.compile("^(4539|4556|4916|4532|4929|4485|4716)\\d{12}$");

    public User login(String username, String password) {
        User user = userRepo.findByKorisnickoIme(username);
        if (user != null && user.getLozinka().equals(hashPassword(password))) {
            return user;
        }
        return null;
    }

    public User registration(UserRegistrationDto dto) {
        if (userRepo.existsByKorisnickoIme(dto.getKorisnickoIme())) {
            throw new IllegalArgumentException("Korisničko ime je zauzeto.");
        }

        if (userRepo.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email nije jedinstven.");
        }

        if (dto.getLozinka() == null || !PASS_PATTERN.matcher(dto.getLozinka()).matches()) {
            throw new IllegalArgumentException("Lozinka ne ispunjava pravila.");
        }

        String brojKartice = normalizeDigits(dto.getBrojKartice());
        if (brojKartice != null && !brojKartice.isBlank()) {
            if (!isValidCard(brojKartice)) {
                throw new IllegalArgumentException("Broj kreditne kartice nije validan po pravilima.");
            }
        } else {
            brojKartice = null;
        }

        User user = new User();
        user.setKorisnickoIme(dto.getKorisnickoIme());
        user.setLozinka(hashPassword(dto.getLozinka()));
        user.setIme(dto.getIme());
        user.setPrezime(dto.getPrezime());
        user.setPol(dto.getPol());
        user.setAdresa(dto.getAdresa());
        user.setKontaktTelefon(dto.getKontaktTelefon());
        user.setEmail(dto.getEmail());
        user.setBrojKartice(brojKartice);
        user.setTipKorisnika(dto.getTipKorisnika());
        user.setStatus(Status.na_cekanju);
        user.setDatum(LocalDateTime.now());

        User savedUser = userRepo.save(user);
        
        String profileImagePath;
        if (dto.getProfilSlika() != null && !dto.getProfilSlika().trim().isEmpty()) {
            profileImagePath = dto.getProfilSlika();
        } else {
            profileImagePath = "/uploads/defaults/owner.jpg";
        }
        
        UserImages userImage = new UserImages();
        userImage.setKorisnikId(savedUser.getId());
        userImage.setPutanja(profileImagePath);
        userImagesRepo.save(userImage);

        return savedUser;

        
    }


    private static String normalizeDigits(String raw) {
        if (raw == null) return null;
        String only = raw.replaceAll("[^0-9]", "");
        return only.isEmpty() ? null : only;
    }

    private static boolean isValidCard(String digits) {
        return DINERS.matcher(digits).matches()
                || MASTERCARD.matcher(digits).matches()
                || VISA.matcher(digits).matches();
    }

    private static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    public void changePassword(ChangePasswordRequest req) {
        User user = userRepo.findByKorisnickoIme(req.getKorisnickoIme());
        if (user == null) {
            throw new IllegalArgumentException("Korisnik ne postoji.");
        }

        String oldHash = hashPassword(req.getStaraLozinka());
        if (!oldHash.equals(user.getLozinka())) {
            throw new IllegalArgumentException("Stara lozinka nije ispravna.");
        }

        String nova = req.getNovaLozinka();
        if (nova == null || !PASS_PATTERN.matcher(nova).matches()) {
            throw new IllegalArgumentException("Nova lozinka ne ispunjava pravila.");
        }

        String newHash = hashPassword(nova);
        if (newHash.equals(user.getLozinka())) {
            throw new IllegalArgumentException("Nova lozinka ne sme biti ista kao stara.");
        }

        user.setLozinka(newHash);
        userRepo.save(user);
    }

}
