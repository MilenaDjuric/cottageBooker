package com.example.backend.api.controller;



import com.example.backend.api.dto.ChangePasswordRequest;
import com.example.backend.api.dto.LoginPostDto;
import com.example.backend.api.dto.UserRegistrationDto;
import com.example.backend.api.model.User;
import com.example.backend.api.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@CrossOrigin(origins = "http://localhost:4200/")
@RequestMapping(value = "/api/v1/auth")
@Validated
public class AuthController {
    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping
    public ResponseEntity<User> login(
            @RequestBody LoginPostDto loginPostDto) {

        User user = authService.login(loginPostDto.getUsername(), loginPostDto.getPassword());
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @PostMapping("/registration")
    public ResponseEntity<User> registration(
            @RequestBody UserRegistrationDto user) {

        User registratedUser = authService.registration(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(registratedUser);
    }

    @PatchMapping("/change-password")
    public ResponseEntity<Void> changePassword(@RequestBody ChangePasswordRequest req) {
        authService.changePassword(req);
        return ResponseEntity.noContent().build(); // 204
    }
}
