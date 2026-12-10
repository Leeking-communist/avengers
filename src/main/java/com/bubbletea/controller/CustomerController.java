package com.bubbletea.controller;

import com.bubbletea.dto.CustomerDto;
import com.bubbletea.dto.CustomerInput;
import com.bubbletea.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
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
}
