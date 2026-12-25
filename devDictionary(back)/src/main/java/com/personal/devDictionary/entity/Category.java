package com.personal.devDictionary.entity;

import jakarta.persistence.*;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "categories")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    @Column(nullable = false, length = 100)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    protected Category() {}

    public Category(String name) {
        this.name = name;
    }

    public Category(String name, User user) {
        this.name = name;
        this.user = user;
    }

    @PrePersist
    private void setCreatedAt(){
        createdAt = LocalDateTime.now();
    }

    public Long getId() {return id;}
    public String getName() {return name;}
    public User getUser() {return user;}

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
