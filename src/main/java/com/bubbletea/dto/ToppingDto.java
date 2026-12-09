package com.bubbletea.dto;

import com.bubbletea.model.Topping;

public record ToppingDto(String code, int priceFen) {
    public static ToppingDto of(Topping t) {
        return new ToppingDto(t.getCode(), t.getPriceFen());
    }
}
