package com.bubbletea;

import com.bubbletea.controller.DrinkController;
import com.bubbletea.controller.GlobalErrors;
import com.bubbletea.controller.ShopSecurityConfig;
import com.bubbletea.dto.DrinkDto;
import com.bubbletea.model.DrinkKind;
import com.bubbletea.service.MenuService;
import com.bubbletea.service.ShopRuleException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DrinkController.class)
@Import({ShopSecurityConfig.class, GlobalErrors.class})
class MenuWebTest {
    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private MenuService menuService;

    @Test
    void listDrinksReturnsJsonArray() throws Exception {
        when(menuService.listDrinks()).thenReturn(List.of(
            new DrinkDto("D04", "Lemon Green Tea", DrinkKind.FRUIT_TEA, 1200, 1600)
        ));

        mvc.perform(get("/api/drinks"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value("D04"))
            .andExpect(jsonPath("$[0].priceLFen").value(1600));
    }

    @Test
    void missingDrinkReturns404Payload() throws Exception {
        when(menuService.getDrink("D99"))
            .thenThrow(ShopRuleException.notFound("UNKNOWN_DRINK", "No drink with id D99"));

        mvc.perform(get("/api/drinks/D99"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("UNKNOWN_DRINK"));
    }
}
