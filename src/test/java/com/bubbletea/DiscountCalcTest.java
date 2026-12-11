package com.bubbletea;

import com.bubbletea.model.CustomerType;
import com.bubbletea.model.Promotion;
import com.bubbletea.service.DiscountCalc;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class DiscountCalcTest {
    @Test
    void studentSingleCupGetsTenPercent() {
        DiscountCalc.Pick pick = DiscountCalc.choose(CustomerType.STUDENT, List.of(2200));
        assertEquals(Promotion.STUDENT, pick.promotion());
        assertEquals(220, pick.discountFen());
    }

    @Test
    void duoWinsOverStudentOnTwoEqualCups() {
        DiscountCalc.Pick pick = DiscountCalc.choose(CustomerType.STUDENT, List.of(1800, 1800));
        assertEquals(Promotion.DUO, pick.promotion());
        assertEquals(900, pick.discountFen());
    }

    @Test
    void regularBigOrderGetsFlat1500() {
        DiscountCalc.Pick pick = DiscountCalc.choose(CustomerType.REGULAR, List.of(10200));
        assertEquals(Promotion.BIG_ORDER, pick.promotion());
        assertEquals(1500, pick.discountFen());
    }
}
