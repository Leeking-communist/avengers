package com.bubbletea.service;

import com.bubbletea.dto.AddCupInput;
import com.bubbletea.dto.CreateOrderInput;
import com.bubbletea.dto.CupDto;
import com.bubbletea.dto.OrderDto;
import com.bubbletea.model.*;
import com.bubbletea.repository.*;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class ShopOrderService {
    private final OrderRepository orders;
    private final CupRepository cups;
    private final CustomerRepository customers;
    private final DrinkRepository drinks;
    private final ToppingRepository toppings;

    public ShopOrderService(
            OrderRepository orders,
            CupRepository cups,
            CustomerRepository customers,
            DrinkRepository drinks,
            ToppingRepository toppings) {
        this.orders = orders;
        this.cups = cups;
        this.customers = customers;
        this.drinks = drinks;
        this.toppings = toppings;
    }

    public OrderDto openOrder(CreateOrderInput input) {
        Customer customer = customers.findById(input.customerId())
            .orElseThrow(() -> ShopRuleException.badRequest("UNKNOWN_CUSTOMER",
                "Customer " + input.customerId() + " not found"));
        Order saved = orders.save(new Order(customer));
        return OrderDto.of(saved, List.of());
    }

    public CupDto addCup(Long orderId, AddCupInput input) {
        Order order = loadOrder(orderId);
        order.ensureEditable();

        Drink drink = drinks.findById(input.drinkId())
            .orElseThrow(() -> ShopRuleException.badRequest("UNKNOWN_DRINK",
                "Drink " + input.drinkId() + " not found"));

        CupPricing.verifyIce(drink.getKind(), input.ice());

        List<String> requested = (input.toppings() == null) ? List.of() : input.toppings();
        CupPricing.verifyToppings(drink.getKind(), requested);

        int toppingTotal = 0;
        List<String> cleanCodes = new ArrayList<>();
        for (String code : requested) {
            if (code == null || code.isBlank()) {
                throw ShopRuleException.badRequest("INVALID_DATA", "Empty topping code");
            }
            Topping topping = toppings.findById(code)
                .orElseThrow(() -> ShopRuleException.badRequest("INVALID_DATA", "Unknown topping " + code));
            toppingTotal += topping.getPriceFen();
            cleanCodes.add(topping.getCode());
        }

        int finalPrice = CupPricing.basePrice(drink.getKind(), drink.getPriceMFen(), input.size()) + toppingTotal;
        Cup saved = cups.save(new Cup(order, drink, input.size(), input.ice(), cleanCodes, finalPrice));
        return CupDto.of(saved);
    }

    public OrderDto getOrder(Long id) {
        Order order = loadOrder(id);
        return OrderDto.of(order, cups.findByOrderIdOrderByIdAsc(id));
    }

    public List<OrderDto> listOrders(OrderStatus status) {
        List<Order> rows = (status == null) ? orders.findAll() : orders.findByStatus(status);
        return toOrderDtos(rows);
    }

    public List<OrderDto> listByCustomer(Long customerId) {
        if (!customers.existsById(customerId)) {
            throw ShopRuleException.notFound("UNKNOWN_CUSTOMER", "Customer " + customerId + " not found");
        }
        return toOrderDtos(orders.findByCustomerIdOrderByCreatedAtDesc(customerId));
    }

    public OrderDto payOrder(Long id) {
        Order order = loadOrder(id);
        List<Cup> cupList = cups.findByOrderIdOrderByIdAsc(id);
        List<Integer> prices = new ArrayList<>();
        for (Cup c : cupList) {
            prices.add(c.getPriceFen());
        }
        order.pay(prices);
        return OrderDto.of(orders.save(order), cupList);
    }

    public OrderDto cancelOrder(Long id) {
        Order order = loadOrder(id);
        order.cancel();
        return OrderDto.of(orders.save(order), cups.findByOrderIdOrderByIdAsc(id));
    }

    private Order loadOrder(Long id) {
        return orders.findById(id)
            .orElseThrow(() -> ShopRuleException.notFound("UNKNOWN_ORDER", "Order " + id + " not found"));
    }

    private List<OrderDto> toOrderDtos(List<Order> rows) {
        List<OrderDto> result = new ArrayList<>();
        for (Order o : rows) {
            result.add(OrderDto.of(o, cups.findByOrderIdOrderByIdAsc(o.getId())));
        }
        return result;
    }
}

