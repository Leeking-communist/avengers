package com.bubbletea.controller;

import com.bubbletea.dto.ToppingDto;
import com.bubbletea.service.MenuService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/toppings")
public class ToppingController {
    private final MenuService menuService;

    public ToppingController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping
    public List<ToppingDto> allToppings() {
        return menuService.listToppings();
    }
}
