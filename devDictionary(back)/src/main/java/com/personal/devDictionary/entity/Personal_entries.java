package com.personal.devDictionary.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

//기본 제공되는 코드의 내용을 수정시 들어가는 테이블
@Entity
@Table(name = "personal_entries")
public class Personal_entries {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private Users users;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entry_id", nullable = false)
    private Entries entries;

    @Column(name = "content", columnDefinition = "MEDIUMTEXT")
    private String content;

    @Column(name = "updatedAt", nullable = false)
    private LocalDateTime updatedAt;

    protected Personal_entries(){};

    public Personal_entries(Users users, Entries entries, String content) {
        this.users = users;
        this.entries = entries;
        this.content = content;
    }

    @PrePersist
    @PreUpdate
    private void setUpdatedAt(){
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {return id;}
    public Users getUsers() {return users;}
    public Entries getEntries() {return entries;}
    public String getContent() {return content;}
}
