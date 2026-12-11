package com.bubbletea.controller;

import com.bubbletea.dto.SalesSummary;
import com.bubbletea.service.SalesReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/report")
public class ReportController {
    private final SalesReportService reportService;

    public ReportController(SalesReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    public SalesSummary summary() {
        return reportService.buildReport();
    }
}
