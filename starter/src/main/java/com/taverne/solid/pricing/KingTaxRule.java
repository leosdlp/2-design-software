package com.taverne.solid.pricing;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class KingTaxRule implements PricingRule {

    private static final double KING_TAX_RATE = 0.05;

    @Override
    public double apply(double baseTotal) {
        return baseTotal * KING_TAX_RATE;
    }
}
