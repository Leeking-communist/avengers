package com.bubbletea.dto;

import com.bubbletea.model.Cup;
import com.bubbletea.model.CupSize;
import com.bubbletea.model.IceLevel;
import java.util.List;

public record CupDto(
    Long id,
    String drinkId,
    String drinkName,
    CupSize size,
    IceLevel ice,
    List<String> toppings,
    int priceFen
) {
    public static CupDto of(Cup c) {
        return new CupDto(
            c.getId(),
            c.getDrink().getId(),
            c.getDrink().getName(),
            c.getSize(),
            c.getIce(),
            c.toppingCodes(),
            c.getPriceFen()
        );
    }
}
