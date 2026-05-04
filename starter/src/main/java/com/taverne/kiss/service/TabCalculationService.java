package com.taverne.kiss.service;

import com.taverne.kiss.model.CalculationResult;
import com.taverne.kiss.model.OrderRequest;
import org.springframework.stereotype.Service;

@Service
public class TabCalculationService {

    private static final double ADVENTURER_MENU_DISCOUNT_RATE = 0.10;

    public CalculationResult calculate(OrderRequest request) {
        double total = request.getItems().stream()
                .mapToDouble(item -> item.getPrice())
                .sum();

        if (hasMealAndDrink(request)) {
            total -= total * ADVENTURER_MENU_DISCOUNT_RATE;
        }

        return new CalculationResult(total);
    }

    private boolean hasMealAndDrink(OrderRequest request) {
        boolean hasMeal = request.getItems().stream()
                .anyMatch(item -> "MEAL".equals(item.getType()));
        boolean hasDrink = request.getItems().stream()
                .anyMatch(item -> "DRINK".equals(item.getType()));
        return hasMeal && hasDrink;
    }
}
