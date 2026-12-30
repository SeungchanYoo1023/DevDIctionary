package com.personal.devDictionary.entity;

import com.personal.devDictionary.exception.ApiException;
import jakarta.persistence.*;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

//즐겨찾기
@Entity
@Table(name = "favorites")
public class Favorite {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entry_id")
    private Entry entry;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_entry_id")
    private User_entry userEntry;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    protected Favorite() {
    }

    public Favorite(User user, Entry entry) {
        this.user = user;
        this.entry = entry;
    }

    public Favorite(User user, User_entry userEntry) {
        this.user = user;
        this.userEntry = userEntry;
    }

    @PrePersist
    private void beforeInsert() {
        checkValidation();
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    private void beforeUpdate() {
        checkValidation();
    }

    private void checkValidation() {
        if ((userEntry == null) == (entry == null)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "CONFLICT",
                    "기본 단어와 개인 단어 중 하나만 선택해야 합니다."
            );
        }
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Entry getEntry() {
        return entry;
    }

    public User_entry getUserEntry() {
        return userEntry;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}