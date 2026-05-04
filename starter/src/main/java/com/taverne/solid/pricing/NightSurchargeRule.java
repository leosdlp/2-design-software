package com.taverne.solid.pricing;

import java.time.LocalTime;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
public class NightSurchargeRule implements PricingRule {

    private static final double NIGHT_SURCHARGE_RATE = 0.10;

    @Override
    public double apply(double baseTotal) {
        return LocalTime.now().getHour() >= 22 ? baseTotal * NIGHT_SURCHARGE_RATE : 0.0;
    }
}
