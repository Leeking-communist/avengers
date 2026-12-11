package com.bubbletea.model;

import com.bubbletea.service.DiscountCalc;
import com.bubbletea.service.ShopRuleException;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "customer_order")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @Column(name = "subtotal_fen")
    private int subtotalFen;

    @Column(name = "discount_fen")
    private int discountFen;

    @Column(name = "total_fen")
    private int totalFen;

    @Enumerated(EnumType.STRING)
    private Promotion promotion;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    protected Order() { }

    public Order(Customer customer) {
        this.customer = customer;
        this.status = OrderStatus.NEW;
        this.subtotalFen = 0;
        this.discountFen = 0;
        this.totalFen = 0;
        this.promotion = Promotion.NONE;
        this.createdAt = LocalDateTime.now();
    }

    public void ensureEditable() {
        if (status != OrderStatus.NEW) {
            throw ShopRuleException.badRequest("INVALID_STATE",
                "Order " + id + " is " + status + " and cannot change");
        }
    }

    public void pay(List<Integer> cupPrices) {
        ensureEditable();
        if (cupPrices.isEmpty()) {
            throw ShopRuleException.badRequest("INVALID_STATE",
                "Order " + id + " needs at least one cup before payment");
        }
        int sum = 0;
        for (int p : cupPrices) {
            sum += p;
        }
        DiscountCalc.Pick pick = DiscountCalc.choose(customer.getType(), cupPrices);
        this.subtotalFen = sum;
        this.discountFen = pick.discountFen();
        this.totalFen = sum - pick.discountFen();
        this.promotion = pick.promotion();
        this.status = OrderStatus.PAID;
    }

    public void cancel() {
        ensureEditable();
        this.status = OrderStatus.CANCELLED;
    }

    public Long getId() { return id; }
    public Customer getCustomer() { return customer; }
    public OrderStatus getStatus() { return status; }
    public int getSubtotalFen() { return subtotalFen; }
    public int getDiscountFen() { return discountFen; }
    public int getTotalFen() { return totalFen; }
    public Promotion getPromotion() { return promotion; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}

