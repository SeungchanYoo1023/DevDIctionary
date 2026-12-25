package com.personal.devDictionary.entity;

import jakarta.persistence.*;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "subcategories")
public class SubCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "name", length = 100, nullable = false)
    @Setter
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    protected SubCategory() {}

    public SubCategory(Category category, String name, User user) {
        this.category = category;
        this.name = name;
        this.user = user;
    }

    @PrePersist
    private void setCreatedAt(){
        createdAt = LocalDateTime.now();
    }

    public Long getId() {return id;}
    public Category getCategory() {return category;}
    public String getName() {return name;}
    public User getUser() {return user;}

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
