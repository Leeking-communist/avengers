package com.bubbletea;

import com.bubbletea.model.DrinkKind;
import com.bubbletea.model.IceLevel;
import com.bubbletea.service.CupPricing;
import com.bubbletea.service.ShopRuleException;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class CupPricingTest {
    @Test
    void largeUpchargeMatchesEachKind() {
        assertEquals(1700, CupPricing.largePrice(DrinkKind.DRINK, 1400));
        assertEquals(2200, CupPricing.largePrice(DrinkKind.FRUIT_TEA, 1800));
        assertEquals(2700, CupPricing.largePrice(DrinkKind.SMOOTHIE, 2200));
    }

    @Test
    void forbiddenIceLevelsThrowRuleError() {
        assertThrows(ShopRuleException.class,
            () -> CupPricing.verifyIce(DrinkKind.FRUIT_TEA, IceLevel.HOT));
        assertThrows(ShopRuleException.class,
            () -> CupPricing.verifyIce(DrinkKind.SMOOTHIE, IceLevel.LESS));
    }

    @Test
    void toppingCountAndDuplicateChecksWork() {
        assertThrows(ShopRuleException.class,
            () -> CupPricing.verifyToppings(DrinkKind.SMOOTHIE, List.of("PEARL", "COCONUT")));
        assertThrows(ShopRuleException.class,
            () -> CupPricing.verifyToppings(DrinkKind.DRINK, List.of("PUDDING", "PUDDING")));
    }
}
