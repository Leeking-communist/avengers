package com.bubbletea.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
public class Cup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;

    @ManyToOne
    @JoinColumn(name = "drink_id")
    private Drink drink;

    @Enumerated(EnumType.STRING)
    private CupSize size;

    @Enumerated(EnumType.STRING)
    private IceLevel ice;

    private String toppings;

    @Column(name = "price_fen")
    private int priceFen;

    protected Cup() { }

    public Cup(Order order, Drink drink, CupSize size, IceLevel ice, List<String> codes, int priceFen) {
        this.order = order;
        this.drink = drink;
        this.size = size;
        this.ice = ice;
        this.toppings = String.join(",", codes);
        this.priceFen = priceFen;
    }

    public List<String> toppingCodes() {
        if (toppings == null || toppings.isBlank()) {
            return List.of();
        }
        return List.of(toppings.split(","));
    }

    public Long getId() { return id; }
    public Order getOrder() { return order; }
    public Drink getDrink() { return drink; }
    public CupSize getSize() { return size; }
    public IceLevel getIce() { return ice; }
    public int getPriceFen() { return priceFen; }
}
