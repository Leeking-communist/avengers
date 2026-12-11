package com.bubbletea.service;

import com.bubbletea.dto.DrinkDto;
import com.bubbletea.dto.ToppingDto;
import com.bubbletea.model.Drink;
import com.bubbletea.model.Topping;
import com.bubbletea.repository.DrinkRepository;
import com.bubbletea.repository.ToppingRepository;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class MenuService {
    private final DrinkRepository drinks;
    private final ToppingRepository toppings;

    public MenuService(DrinkRepository drinks, ToppingRepository toppings) {
        this.drinks = drinks;
        this.toppings = toppings;
    }

    public List<DrinkDto> listDrinks() {
        List<DrinkDto> result = new ArrayList<>();
        for (Drink d : drinks.findAllByOrderByPriceMFenAsc()) {
            result.add(DrinkDto.of(d));
        }
        return result;
    }

    public DrinkDto getDrink(String id) {
        Drink found = drinks.findById(id)
            .orElseThrow(() -> ShopRuleException.notFound("UNKNOWN_DRINK", "No drink with id " + id));
        return DrinkDto.of(found);
    }

    public List<ToppingDto> listToppings() {
        List<ToppingDto> result = new ArrayList<>();
        for (Topping t : toppings.findAll()) {
            result.add(ToppingDto.of(t));
        }
        return result;
    }
}
