package com.bubbletea.controller;

import com.bubbletea.dto.AddCupInput;
import com.bubbletea.dto.CreateOrderInput;
import com.bubbletea.dto.CupDto;
import com.bubbletea.dto.OrderDto;
import com.bubbletea.model.OrderStatus;
import com.bubbletea.service.ShopOrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final ShopOrderService orderService;

    public OrderController(ShopOrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderDto> create(@Valid @RequestBody CreateOrderInput input) {
        OrderDto created = orderService.openOrder(input);
        return ResponseEntity.created(URI.create("/api/orders/" + created.id())).body(created);
    }

    @PostMapping("/{id}/cups")
    public ResponseEntity<CupDto> addCup(@PathVariable Long id, @Valid @RequestBody AddCupInput input) {
        CupDto created = orderService.addCup(id, input);
        return ResponseEntity.created(URI.create("/api/orders/" + id + "/cups/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    public OrderDto oneOrder(@PathVariable Long id) {
        return orderService.getOrder(id);
    }

    @GetMapping
    public List<OrderDto> list(@RequestParam(required = false) OrderStatus status) {
        return orderService.listOrders(status);
    }

    @PostMapping("/{id}/pay")
    public OrderDto pay(@PathVariable Long id) {
        return orderService.payOrder(id);
    }

    @PostMapping("/{id}/cancel")
    public OrderDto cancel(@PathVariable Long id) {
        return orderService.cancelOrder(id);
    }
}
