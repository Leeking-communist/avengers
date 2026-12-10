package com.bubbletea.dto;

import jakarta.validation.constraints.NotNull;

public record CreateOrderInput(@NotNull Long customerId) { }

