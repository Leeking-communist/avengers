package com.bubbletea.service;

import com.bubbletea.dto.CustomerDto;
import com.bubbletea.dto.CustomerInput;
import com.bubbletea.model.Customer;
import com.bubbletea.repository.CustomerRepository;
import com.bubbletea.repository.OrderRepository;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class CustomerService {
    private final CustomerRepository customers;
    private final OrderRepository orders;

    public CustomerService(CustomerRepository customers, OrderRepository orders) {
        this.customers = customers;
        this.orders = orders;
    }

    public List<CustomerDto> listAll() {
        List<CustomerDto> result = new ArrayList<>();
        for (Customer c : customers.findAll()) {
            result.add(CustomerDto.of(c));
        }
        return result;
    }

    public CustomerDto getOne(Long id) {
        return CustomerDto.of(loadCustomer(id));
    }

    public CustomerDto create(CustomerInput input) {
        Customer saved = customers.save(new Customer(input.name().trim(), input.type()));
        return CustomerDto.of(saved);
    }

    public CustomerDto update(Long id, CustomerInput input) {
        Customer target = loadCustomer(id);
        target.rename(input.name().trim());
        target.changeType(input.type());
        return CustomerDto.of(customers.save(target));
    }

    public void remove(Long id) {
        Customer target = loadCustomer(id);
        if (orders.existsByCustomerId(id)) {
            throw ShopRuleException.badRequest("CUSTOMER_HAS_ORDERS",
                "Customer " + id + " already placed orders");
        }
        customers.delete(target);
    }

    private Customer loadCustomer(Long id) {
        return customers.findById(id)
            .orElseThrow(() -> ShopRuleException.notFound("UNKNOWN_CUSTOMER",
                "Customer " + id + " not found"));
    }
}
