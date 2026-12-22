package com.personal.devDictionary.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "subcategories")
public class SubCategories {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Categories categories;

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private Users users;

    protected SubCategories() {}

    public SubCategories(Categories categories, String name) {
        this.categories = categories;
        this.name = name;
    }

    public SubCategories(Categories categories, String name, Users users) {
        this.categories = categories;
        this.name = name;
        this.users = users;
    }

    public Long getId() {return id;}
    public Categories getCategories() {return categories;}
    public String getName() {return name;}
    public Users getUsers() {return users;}
}
