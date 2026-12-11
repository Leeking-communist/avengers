package com.bubbletea;

import com.bubbletea.controller.CustomerController;
import com.bubbletea.controller.GlobalErrors;
import com.bubbletea.controller.ShopSecurityConfig;
import com.bubbletea.dto.CustomerDto;
import com.bubbletea.model.CustomerType;
import com.bubbletea.service.CustomerService;
import com.bubbletea.service.DrinkAdvisorService;
import com.bubbletea.service.ShopOrderService;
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

@WebMvcTest(CustomerController.class)
@Import({ShopSecurityConfig.class, GlobalErrors.class})
class CustomerWebTest {
    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CustomerService customerService;

    @MockitoBean
    private ShopOrderService orderService;

    @MockitoBean
    private DrinkAdvisorService advisorService;

    @Test
    void listCustomersReturnsJsonArray() throws Exception {
        when(customerService.listAll()).thenReturn(List.of(
            new CustomerDto(1L, "Li Wei", CustomerType.STUDENT)
        ));

        mvc.perform(get("/api/customers"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].name").value("Li Wei"))
            .andExpect(jsonPath("$[0].type").value("STUDENT"));
    }

    @Test
    void unknownCustomerReturns404ErrorJson() throws Exception {
        when(customerService.getOne(99L))
            .thenThrow(ShopRuleException.notFound("UNKNOWN_CUSTOMER", "Customer 99 not found"));

        mvc.perform(get("/api/customers/99"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("UNKNOWN_CUSTOMER"));
    }
}
