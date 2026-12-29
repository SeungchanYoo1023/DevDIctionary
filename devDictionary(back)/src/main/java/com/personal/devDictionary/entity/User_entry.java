package com.personal.devDictionary.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

//기본 제공되는 코드정보 외에 유저 개인이 등록하는 정보
@Entity
@Table(name = "user_entries")
public class User_entry {
    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subcategory_id")
    private SubCategory subCategory;

    @Column(name = "title", length = 200, nullable = false)
    private String title;

    @Column(name = "type", length = 50, nullable = false)
    private String type;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "parameter", length = 255)
    private String parameter;

    @Column(name = "return_value", length = 255)
    private String return_value;

    @Column(name = "content", columnDefinition = "MEDIUMTEXT")
    private String content;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected User_entry(){}

    public User_entry(User user, SubCategory subCategory, String title, String type, String description, String parameter, String return_value, String content) {
        this.user = user;
        this.subCategory = subCategory;
        this.title = title;
        this.type = type;
        this.description = description;
        this.parameter = parameter;
        this.return_value = return_value;
        this.content = content;
    }

    @PrePersist
    private void setCreatedAt(){
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    private void setUpdatedAt(){
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {return id;}
    public User getUser() {return user;}
    public SubCategory getSubCategory() {return subCategory;}
    public String getTitle() {return title;}
    public String getType() {return type;}
    public String getDescription() {return description;}
    public String getParameter() {return parameter;}
    public String getReturn_value() {return return_value;}
    public String getContent() {return content;}
    public LocalDateTime getCreatedAt() {return createdAt;}
    public LocalDateTime getUpdatedAt() {return updatedAt;}

    public void edit(SubCategory subCategory, String title, String type, String description, String parameter, String return_value, String content){
        this.subCategory = subCategory;
        this.title = title;
        this.type = type;
        this.description = description;
        this.parameter = parameter;
        this.return_value = return_value;
        this.content = content;
    }
}
