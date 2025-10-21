package com.example.backend.api.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.file.*;
import java.util.UUID;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/media")
public class MediaController {

    @Value("${app.upload.root}")
    private String uploadRoot;

    @Value("${app.upload.profilesDir}")
    private String profilesDir;

    @Value("${app.upload.cottagesDir}")
    private String cottagesDir;

    @PostMapping(value = "/profile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UploadResponse> uploadProfile(@RequestPart("file") MultipartFile file) throws Exception {
        String ct = file.getContentType();
        if (ct == null || !(ct.equals("image/jpeg") || ct.equals("image/png"))) {
            return ResponseEntity.badRequest().body(new UploadResponse(null, "Dozvoljeni su samo JPG/PNG."));
        }

        try (InputStream in = file.getInputStream()) {
            BufferedImage img = ImageIO.read(in);
            if (img == null) return ResponseEntity.badRequest().body(new UploadResponse(null, "Slika je oštećena."));
            int w = img.getWidth(), h = img.getHeight();
            if (w < 100 || h < 100 || w > 300 || h > 300) {
                return ResponseEntity.badRequest().body(new UploadResponse(null, "Dimenzije moraju biti između 100x100 i 300x300."));
            }
        }

        String ext = ct.equals("image/png") ? ".png" : ".jpg";
        String filename = "profile_" + UUID.randomUUID() + ext;

        Path dir = Paths.get(uploadRoot, profilesDir);
        Files.createDirectories(dir);
        Path target = dir.resolve(filename);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        String publicPath = "/uploads/" + profilesDir + "/" + filename;
        return ResponseEntity.ok(new UploadResponse(publicPath, null));
    }

    @PostMapping(value = "/cottage", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UploadResponse> uploadCottageImage(@RequestPart("file") MultipartFile file) throws Exception {
        String ct = file.getContentType();
        if (ct == null || !(ct.equals("image/jpeg") || ct.equals("image/png"))) {
            return ResponseEntity.badRequest().body(new UploadResponse(null, "Dozvoljeni su samo JPG/PNG."));
        }

        try (InputStream in = file.getInputStream()) {
            BufferedImage img = ImageIO.read(in);
            if (img == null) return ResponseEntity.badRequest().body(new UploadResponse(null, "Slika je oštećena."));
        }

        String ext = ct.equals("image/png") ? ".png" : ".jpg";
        String filename = "cottage_" + UUID.randomUUID() + ext;

        Path dir = Paths.get(uploadRoot, cottagesDir);
        Files.createDirectories(dir);
        Path target = dir.resolve(filename);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        String publicPath = "/uploads/" + cottagesDir + "/" + filename;
        return ResponseEntity.ok(new UploadResponse(publicPath, null));
    }

    public record UploadResponse(String path, String error) {}
}
