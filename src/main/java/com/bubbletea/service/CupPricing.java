package com.bubbletea.service;

import com.bubbletea.model.CupSize;
import com.bubbletea.model.DrinkKind;
import com.bubbletea.model.IceLevel;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CupPricing {
    public static int largePrice(DrinkKind kind, int mediumFen) {
        int extra = switch (kind) {
            case DRINK -> 300;
            case FRUIT_TEA -> 400;
            case SMOOTHIE -> 500;
        };
        return mediumFen + extra;
    }

    public static int basePrice(DrinkKind kind, int mediumFen, CupSize size) {
        if (size == CupSize.L) {
            return largePrice(kind, mediumFen);
        }
        return mediumFen;
    }

    public static void verifyIce(DrinkKind kind, IceLevel ice) {
        if (kind == DrinkKind.FRUIT_TEA && ice == IceLevel.HOT) {
            throw ShopRuleException.badRequest("ICE_NOT_ALLOWED", "Fruit tea cannot be served hot");
        }
        if (kind == DrinkKind.SMOOTHIE && ice != IceLevel.NORMAL) {
            throw ShopRuleException.badRequest("ICE_NOT_ALLOWED", "Smoothie only supports NORMAL ice");
        }
    }

    public static void verifyToppings(DrinkKind kind, List<String> codes) {
        int limit = (kind == DrinkKind.SMOOTHIE) ? 1 : 3;
        if (codes.size() > limit) {
            throw ShopRuleException.badRequest("TOO_MANY_TOPPINGS",
                "At most " + limit + " toppings allowed for " + kind);
        }
        Set<String> picked = new HashSet<>();
        for (String code : codes) {
            if (!picked.add(code)) {
                throw ShopRuleException.badRequest("DUPLICATE_TOPPING",
                    "Duplicate topping: " + code);
            }
        }
    }
}
