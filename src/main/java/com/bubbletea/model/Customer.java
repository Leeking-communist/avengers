package com.bubbletea.model;

import jakarta.persistence.*;

@Entity
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @Enumerated(EnumType.STRING)
    private CustomerType type;

    protected Customer() { }

    public Customer(String name, CustomerType type) {
        this.name = name;
        this.type = type;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public CustomerType getType() { return type; }
    public void rename(String name) { this.name = name; }
    public void changeType(CustomerType type) { this.type = type; }
}
