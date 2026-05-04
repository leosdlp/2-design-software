package com.taverne.solid.service;

import com.taverne.solid.model.ConsumableItem;
import com.taverne.solid.model.PoisonousDrink;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class MenuSafetyService {

    public String consumeCheck() {
        List<ConsumableItem> menu = List.of(new ConsumableItem(), new PoisonousDrink());
        return menu.stream()
                .map(item -> item.isSafeToConsume() ? "safe" : "danger")
                .collect(Collectors.joining("\n", "", "\n"));
    }
}
