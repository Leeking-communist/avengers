package com.bubbletea.dto;

import com.bubbletea.model.Drink;
import com.bubbletea.model.DrinkKind;
import com.bubbletea.service.CupPricing;

public record DrinkDto(String id, String name, DrinkKind kind, int priceMFen, int priceLFen) {
    public static DrinkDto of(Drink d) {
        return new DrinkDto(
            d.getId(),
            d.getName(),
            d.getKind(),
            d.getPriceMFen(),
            CupPricing.largePrice(d.getKind(), d.getPriceMFen())
        );
    }
}
