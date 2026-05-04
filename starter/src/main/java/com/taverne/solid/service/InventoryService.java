package com.taverne.solid.service;

import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class InventoryService {

    private final Map<String, Integer> stock = new HashMap<>();

    public InventoryService() {
        stock.put("ALE", 100);
        stock.put("BREAD", 50);
        stock.put("STEW", 30);
    }

    public boolean hasStock(String item, int quantity) {
        return stock.containsKey(item) && stock.get(item) >= quantity;
    }

    public void decrement(String item, int quantity) {
        stock.put(item, stock.get(item) - quantity);
    }
}
