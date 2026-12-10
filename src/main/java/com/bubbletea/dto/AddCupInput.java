
package com.bubbletea.dto;

import com.bubbletea.model.CupSize;
import com.bubbletea.model.IceLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record AddCupInput(
    @NotBlank String drinkId,
    @NotNull CupSize size,
    @NotNull IceLevel ice,
    List<String> toppings
) { }
