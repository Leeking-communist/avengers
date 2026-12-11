package com.bubbletea.controller;

import com.bubbletea.dto.CustomerDto;
import com.bubbletea.dto.CustomerInput;
import com.bubbletea.dto.DrinkHint;
import com.bubbletea.dto.OrderDto;
import com.bubbletea.service.CustomerService;
import com.bubbletea.service.DrinkAdvisorService;
import com.bubbletea.service.ShopOrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerService customerService;
    private final ShopOrderService orderService;
    private final DrinkAdvisorService advisorService;

    public CustomerController(
            CustomerService customerService,
            ShopOrderService orderService,
            DrinkAdvisorService advisorService) {
        this.customerService = customerService;
        this.orderService = orderService;
        this.advisorService = advisorService;
    }

    @GetMapping
    public List<CustomerDto> allCustomers() {
        return customerService.listAll();
    }

    @GetMapping("/{id}")
    public CustomerDto oneCustomer(@PathVariable Long id) {
        return customerService.getOne(id);
    }

    @PostMapping
    public ResponseEntity<CustomerDto> create(@Valid @RequestBody CustomerInput input) {
        CustomerDto saved = customerService.create(input);
        return ResponseEntity.created(URI.create("/api/customers/" + saved.id())).body(saved);
    }

    @PutMapping("/{id}")
    public CustomerDto update(@PathVariable Long id, @Valid @RequestBody CustomerInput input) {
        return customerService.update(id, input);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        customerService.remove(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/orders")
    public List<OrderDto> history(@PathVariable Long id) {
        return orderService.listByCustomer(id);
    }

    @GetMapping("/{id}/suggestion")
    public DrinkHint suggestion(@PathVariable Long id) {
        return advisorService.suggestFor(id);
    }
}
