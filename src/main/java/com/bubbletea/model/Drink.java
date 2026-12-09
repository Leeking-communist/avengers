package com.bubbletea.model;

import jakarta.persistence.*;

@Entity
public class Drink {
    @Id
    private String id;
    private String name;
    @Enumerated(EnumType.STRING)
    private DrinkKind kind;
    @Column(name = "price_m_fen")
    private int priceMFen;

    protected Drink() { }

    public Drink(String id, String name, DrinkKind kind, int priceMFen) {
        this.id = id;
        this.name = name;
        this.kind = kind;
        this.priceMFen = priceMFen;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public DrinkKind getKind() { return kind; }
    public int getPriceMFen() { return priceMFen; }
}
