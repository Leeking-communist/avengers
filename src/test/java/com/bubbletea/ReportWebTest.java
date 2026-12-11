package com.bubbletea;

import com.bubbletea.controller.GlobalErrors;
import com.bubbletea.controller.ReportController;
import com.bubbletea.controller.ShopSecurityConfig;
import com.bubbletea.dto.SalesSummary;
import com.bubbletea.service.SalesReportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration;
import org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReportController.class)
@ImportAutoConfiguration({SecurityAutoConfiguration.class, ServletWebSecurityAutoConfiguration.class})
@Import({ShopSecurityConfig.class, GlobalErrors.class})
class ReportWebTest {
    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private SalesReportService reportService;

    @Test
    void guestCannotReadReport() throws Exception {
        mvc.perform(get("/api/report"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void ownerReceivesSalesSummary() throws Exception {
        when(reportService.buildReport()).thenReturn(new SalesSummary(16060, 4));

        mvc.perform(get("/api/report")
                .header("Authorization", "Basic b3duZXI6b3duZXIxMjM="))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.revenueFen").value(16060))
            .andExpect(jsonPath("$.paidOrders").value(4));
    }
}