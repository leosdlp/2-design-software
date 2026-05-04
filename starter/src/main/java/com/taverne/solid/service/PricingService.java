package com.taverne.solid.service;

import com.taverne.solid.pricing.PricingRule;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PricingService {

    private final List<PricingRule> pricingRules;

    public PricingService(List<PricingRule> pricingRules) {
        this.pricingRules = pricingRules;
    }

    public double calculateTotal(double unitPrice, int quantity) {
        double baseTotal = unitPrice * quantity;
        double adjustments = pricingRules.stream()
                .mapToDouble(rule -> rule.apply(baseTotal))
                .sum();
        return baseTotal + adjustments;
    }
}
