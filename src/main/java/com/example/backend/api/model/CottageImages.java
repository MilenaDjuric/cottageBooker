package com.example.backend.api.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "slike_vikendica")
@Data
@NoArgsConstructor
public class CottageImages {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "vikendica_id", nullable = false)
    private Long vikendicaId;

    @Column(name = "putanja", nullable = false, length = 255)
    private String putanja;

    @Column(name = "redosled", nullable = false)
    private Integer redosled = 0;
}

