package com.bubbletea.dto;

import com.bubbletea.model.Cup;
import com.bubbletea.model.Order;
import com.bubbletea.model.OrderStatus;
import com.bubbletea.model.Promotion;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public record OrderDto(
    Long id,
    Long customerId,
    OrderStatus status,
    List<CupDto> cups,
    int subtotalFen,
    int discountFen,
    int totalFen,
    Promotion promotion,
    LocalDateTime createdAt
) {
    public static OrderDto of(Order order, List<Cup> cupList) {
        List<CupDto> cupDtos = new ArrayList<>();
        for (Cup c : cupList) {
            cupDtos.add(CupDto.of(c));
        }
        return new OrderDto(
            order.getId(),
            order.getCustomer().getId(),
            order.getStatus(),
            cupDtos,
            order.getSubtotalFen(),
            order.getDiscountFen(),
            order.getTotalFen(),
            order.getPromotion(),
            order.getCreatedAt()
        );
    }
}

