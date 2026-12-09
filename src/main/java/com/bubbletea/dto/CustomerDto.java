package com.bubbletea.dto;

import com.bubbletea.model.Customer;
import com.bubbletea.model.CustomerType;

public record CustomerDto(Long id, String name, CustomerType type) {
    public static CustomerDto of(Customer c) {
        return new CustomerDto(c.getId(), c.getName(), c.getType());
    }
}
