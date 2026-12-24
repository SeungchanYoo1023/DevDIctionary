package com.personal.devDictionary.entity;

import com.personal.devDictionary.exception.ApiException;
import jakarta.persistence.*;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class Users {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100, nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column
    private String passwordHash;

    @Column(name = "google_sub", unique = true)
    private String googleSub;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Users() {}

    public Users(String name, String email, String passwordHash, String googleSub) {

        if ((passwordHash == null) == (googleSub == null)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Conflict",
                    "회원등록 실패"
            );
        }
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.googleSub = googleSub;
    }

    @PrePersist
    private void setCreatedAt(){
        createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getGoogleSub() {
        return googleSub;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}