package com.bubbletea.controller;

import com.bubbletea.dto.DrinkDto;
import com.bubbletea.service.MenuService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/drinks")
public class DrinkController {
    private final MenuService menuService;

    public DrinkController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping
    public List<DrinkDto> allDrinks() {
        return menuService.listDrinks();
    }

    @GetMapping("/{id}")
    public DrinkDto oneDrink(@PathVariable String id) {
        return menuService.getDrink(id);
    }
}
