package com.bubbletea;

import com.bubbletea.controller.GlobalErrors;
import com.bubbletea.controller.OrderController;
import com.bubbletea.controller.ShopSecurityConfig;
import com.bubbletea.dto.OrderDto;
import com.bubbletea.model.OrderStatus;
import com.bubbletea.model.Promotion;
import com.bubbletea.service.ShopOrderService;
import com.bubbletea.service.ShopRuleException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
@Import({ShopSecurityConfig.class, GlobalErrors.class})
class OrderWebTest {
    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ShopOrderService orderService;

    @Test
    void getOrderReturnsDtoJson() throws Exception {
        OrderDto dto = new OrderDto(1L, 1L, OrderStatus.NEW, List.of(), 0, 0, 0, Promotion.NONE, LocalDateTime.now());
        when(orderService.getOrder(1L)).thenReturn(dto);

        mvc.perform(get("/api/orders/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.status").value("NEW"));
    }

    @Test
    void payUnknownOrderReturns404Json() throws Exception {
        when(orderService.payOrder(99L))
            .thenThrow(ShopRuleException.notFound("UNKNOWN_ORDER", "Order 99 not found"));

        mvc.perform(post("/api/orders/99/pay"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("UNKNOWN_ORDER"));
    }
}
