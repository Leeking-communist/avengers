package com.bubbletea;

import com.bubbletea.model.*;
import com.bubbletea.service.ShopRuleException;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class OrderLifecycleTest {
    @Test
    void payingNewOrderSetsTotalsAndPromotion() {
        Order order = new Order(new Customer("Chen Yu", CustomerType.STUDENT));
        order.pay(List.of(2200));
        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(2200, order.getSubtotalFen());
        assertEquals(220, order.getDiscountFen());
        assertEquals(1980, order.getTotalFen());
        assertEquals(Promotion.STUDENT, order.getPromotion());
    }

    @Test
    void cannotPayWithoutCups() {
        Order order = new Order(new Customer("Chen Yu", CustomerType.REGULAR));
        assertThrows(ShopRuleException.class, () -> order.pay(List.of()));
    }

    @Test
    void paidOrderRejectsSecondPayOrCancel() {
        Order order = new Order(new Customer("Chen Yu", CustomerType.REGULAR));
        order.pay(List.of(1400));
        assertThrows(ShopRuleException.class, () -> order.pay(List.of(1400)));
        assertThrows(ShopRuleException.class, order::cancel);
    }
}

