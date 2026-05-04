package com.taverne.solid.service;

import com.taverne.solid.model.OrderRequest;
import com.taverne.solid.repository.INotificationRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final List<OrderRequest> orders = new ArrayList<>();
    private final InventoryService inventoryService;
    private final PricingService pricingService;
    private final INotificationRepository notificationRepository;

    public OrderService(
            InventoryService inventoryService,
            PricingService pricingService,
            INotificationRepository notificationRepository
    ) {
        this.inventoryService = inventoryService;
        this.pricingService = pricingService;
        this.notificationRepository = notificationRepository;
    }

    public String processOrder(OrderRequest request) {
        if (!inventoryService.hasStock(request.getItem(), request.getQty())) {
            return "Stock insuffisant";
        }

        inventoryService.decrement(request.getItem(), request.getQty());
        double total = pricingService.calculateTotal(request.getPrice(), request.getQty());
        orders.add(request);
        notificationRepository.save("Order: " + request.getItem() + " x" + request.getQty());
        return "Total = " + total + " po";
    }
}
