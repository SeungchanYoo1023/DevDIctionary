package com.personal.devDictionary.entity;

import jakarta.persistence.*;
import org.springframework.cglib.core.Local;

import java.time.LocalDateTime;

@Entity
@Table(name = "categories")
public class Categories {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private Users users;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    protected Categories() {}

    public Categories(String name) {
        this.name = name;
    }

    public Categories(String name, Users users) {
        this.name = name;
        this.users = users;
    }

    @PrePersist
    private void setCreatedAt(){
        createdAt = LocalDateTime.now();
    }

    public Long getId() {return id;}
    public String getName() {return name;}
    public Users getUsers() {return users;}

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
