package com.alpha.pollsapp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String provider;

    @Column(name = "provider_id", nullable = false)
    private String providerId;

    @Setter
    private String name;

    @Setter
    private String email;

    protected User() {

    }
    public User(String provider, String providerId, String name, String email) {
        this.provider = provider;
        this.providerId = providerId;
        this.name = name;
        this.email = email;
    }
}
