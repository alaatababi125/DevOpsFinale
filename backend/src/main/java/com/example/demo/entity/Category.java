package com.example.demo.entity;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name; // e.g., "RAM", "Keyboards"

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL)
    @com.fasterxml.jackson.annotation.JsonIgnore // Add this line!: sala7t beha error 404 mtaa tkhalwidha ben produit et catégorie
    private List<Product> products;

    // --- 1. DEFAULT CONSTRUCTOR (Required by JPA) ---
    public Category() {
    }

    // --- 2. CONSTRUCTOR FOR INITIALIZATION ---
    // This allows: new Category(null, "Hardware")
    public Category(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    // --- 3. GETTERS AND SETTERS ---
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Product> getProducts() {
        return products;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
    }
}