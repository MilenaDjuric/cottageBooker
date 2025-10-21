package com.example.backend.api.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "slike_korisnika")
@Data
@NoArgsConstructor
public class UserImages {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "korisnik_id", nullable = false, unique = true)
  private Long korisnikId;

  @Column(name = "putanja", nullable = false, length = 250)
  private String putanja;
}
