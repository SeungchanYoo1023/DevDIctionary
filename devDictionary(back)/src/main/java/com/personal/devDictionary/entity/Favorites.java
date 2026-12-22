package com.personal.devDictionary.entity;

import com.personal.devDictionary.exception.ApiException;
import jakarta.persistence.*;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

//즐겨찾기
@Entity
@Table(name = "favorites")
public class Favorites {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private Users users;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entry_id")
    private Entries entries;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_entry_id")
    private User_entries user_entries;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    protected Favorites() {
    }

    public Favorites(Users users, Entries entries) {
        this.users = users;
        this.entries = entries;
    }

    public Favorites(Users users, User_entries user_entries) {
        this.users = users;
        this.user_entries = user_entries;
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
        if ((user_entries == null) == (entries == null)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Conflict",
                    "기본 단어와 개인 단어 중 하나만 선택해야 합니다."
            );
        }
    }
}