package com.personal.devDictionary.entity;

import jakarta.persistence.*;
import lombok.Setter;

import java.time.LocalDateTime;

//기본 제공되는 코드의 내용을 수정시 들어가는 테이블
@Entity
@Table(name = "personal_entries")
public class Personal_entry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entry_id", nullable = false)
    private Entry entry;

    @Column(name = "content", columnDefinition = "MEDIUMTEXT")
    @Setter
    private String content;

    @Column(name = "updatedAt", nullable = false)
    private LocalDateTime updatedAt;

    protected Personal_entry(){};

    public Personal_entry(User user, Entry entry, String content) {
        this.user = user;
        this.entry = entry;
        this.content = content;
    }

    @PrePersist
    @PreUpdate
    private void setUpdatedAt(){
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {return id;}
    public User getUser() {return user;}
    public Entry getEntry() {return entry;}
    public String getContent() {return content;}

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
