package com.bubbletea.service;

import com.bubbletea.dto.DrinkHint;
import com.bubbletea.model.Cup;
import com.bubbletea.model.Customer;
import com.bubbletea.model.Drink;
import com.bubbletea.model.Order;
import com.bubbletea.repository.CupRepository;
import com.bubbletea.repository.CustomerRepository;
import com.bubbletea.repository.DrinkRepository;
import com.bubbletea.repository.OrderRepository;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

@Service
public class DrinkAdvisorService {
    private final CustomerRepository customers;
    private final OrderRepository orders;
    private final CupRepository cups;
    private final DrinkRepository drinks;

    public DrinkAdvisorService(
            CustomerRepository customers,
            OrderRepository orders,
            CupRepository cups,
            DrinkRepository drinks) {
        this.customers = customers;
        this.orders = orders;
        this.cups = cups;
        this.drinks = drinks;
    }

    public DrinkHint suggestFor(Long customerId) {
        Customer customer = customers.findById(customerId)
            .orElseThrow(() -> ShopRuleException.notFound("UNKNOWN_CUSTOMER",
                "Customer " + customerId + " not found"));

        List<String> history = new ArrayList<>();
        for (Order o : orders.findByCustomerIdOrderByCreatedAtDesc(customerId)) {
            for (Cup c : cups.findByOrderIdOrderByIdAsc(o.getId())) {
                history.add(c.getDrink().getName() + " " + c.getSize() + " " + c.getIce());
            }
        }

        String apiKey = System.getenv("DEEPSEEK_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            // shortcut: local fallback when DEEPSEEK_API_KEY env var is unset
            String text = history.isEmpty()
                ? "Try Classic Milk Tea (size M, LESS ice) with PEARL."
                : "After " + history.get(0) + ", try Mango Fruit Tea (LESS ice, COCONUT).";
            return new DrinkHint(customerId, text);
        }

        List<String> menuNames = new ArrayList<>();
        for (Drink d : drinks.findAllByOrderByPriceMFenAsc()) {
            menuNames.add(d.getId() + " " + d.getName());
        }

        String prompt = "Customer: " + customer.getName() + " (" + customer.getType() + "). "
            + "Past cups: " + (history.isEmpty() ? "none" : String.join("; ", history)) + ". "
            + "Menu: " + String.join(", ", menuNames) + ". Suggest one drink in one short sentence.";

        return new DrinkHint(customerId, askDeepSeek(apiKey, prompt));
    }

    private String askDeepSeek(String apiKey, String prompt) {
        try {
            String safe = prompt.replace("\\", "\\\\").replace("\"", "\\\"");
            String body = "{\"model\":\"deepseek-chat\",\"messages\":[{\"role\":\"user\",\"content\":\"" + safe + "\"}]}";

            HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("https://api.deepseek.com/chat/completions"))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

            HttpResponse<String> res = HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString());
            String raw = res.body();
            int pos = raw.indexOf("\"content\":\"");
            if (pos < 0) {
                return "Try Taro Milk Tea (size M, LESS ice, PUDDING).";
            }
            int from = pos + 11;
            int to = raw.indexOf("\"", from);
            return (to > from) ? raw.substring(from, to).replace("\\n", " ") : "Try Classic Milk Tea.";
        } catch (Exception ex) {
            return "Try Lemon Green Tea (size M, LESS ice, COCONUT).";
        }
    }
}

