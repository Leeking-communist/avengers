package com.bubbletea.service;

import com.bubbletea.model.CustomerType;
import com.bubbletea.model.Promotion;
import java.util.List;

public class DiscountCalc {
    public record Pick(Promotion promotion, int discountFen) { }

    public static Pick choose(CustomerType customerType, List<Integer> cupPrices) {
        int subtotal = 0;
        int cheapest = Integer.MAX_VALUE;
        for (int p : cupPrices) {
            subtotal += p;
            if (p < cheapest) {
                cheapest = p;
            }
        }

        int studentCut = (customerType == CustomerType.STUDENT) ? subtotal * 10 / 100 : 0;
        int duoCut = (cupPrices.size() >= 2) ? cheapest / 2 : 0;
        int bigCut = (subtotal >= 10000) ? 1500 : 0;

        // Tie-break follows contract order: STUDENT > DUO > BIG_ORDER
        Promotion chosen = Promotion.NONE;
        int best = 0;
        if (studentCut > best) {
            chosen = Promotion.STUDENT;
            best = studentCut;
        }
        if (duoCut > best) {
            chosen = Promotion.DUO;
            best = duoCut;
        }
        if (bigCut > best) {
            chosen = Promotion.BIG_ORDER;
            best = bigCut;
        }
        return new Pick(chosen, best);
    }
}

