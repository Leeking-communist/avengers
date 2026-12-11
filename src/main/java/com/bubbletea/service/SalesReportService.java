package com.bubbletea.service;

import com.bubbletea.dto.SalesSummary;
import com.bubbletea.model.Order;
import com.bubbletea.model.OrderStatus;
import com.bubbletea.repository.OrderRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SalesReportService {
    private final OrderRepository orders;

    public SalesReportService(OrderRepository orders) {
        this.orders = orders;
    }

    public SalesSummary buildReport() {
        List<Order> paid = orders.findByStatus(OrderStatus.PAID);
        int revenue = 0;
        for (Order o : paid) {
            revenue += o.getTotalFen();
        }
        return new SalesSummary(revenue, paid.size());
    }
}

