package com.taverne.solid.controller;

import com.taverne.solid.model.OrderRequest;
import com.taverne.solid.service.MenuSafetyService;
import com.taverne.solid.service.OrderService;
import org.springframework.web.bind.annotation.*;

@RestController
public class TavernManager {

    private final OrderService orderService;
    private final MenuSafetyService menuSafetyService;

    public TavernManager(OrderService orderService, MenuSafetyService menuSafetyService) {
        this.orderService = orderService;
        this.menuSafetyService = menuSafetyService;
    }

    @PostMapping("/api/order")
    public String processOrder(@RequestBody OrderRequest request) {
        return orderService.processOrder(request);
    }

    @GetMapping("/api/consume-check")
    public String consumeCheck() {
        return menuSafetyService.consumeCheck();
    }
}
