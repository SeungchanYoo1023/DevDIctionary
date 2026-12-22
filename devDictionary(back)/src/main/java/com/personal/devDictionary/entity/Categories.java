package com.personal.devDictionary.entity;

import jakarta.persistence.*;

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

    protected Categories() {}

    public Categories(String name) {
        this.name = name;
    }

    public Categories(String name, Users users) {
        this.name = name;
        this.users = users;
    }

    public Long getId() {return id;}
    public String getName() {return name;}
    public Users getUsers() {return users;}
}
