package com.taverne.solid.pricing;

import java.time.DayOfWeek;
import java.time.LocalDate;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(3)
public class WeekendDiscountRule implements PricingRule {

    private static final double WEEKEND_DISCOUNT_RATE = 0.05;

    @Override
    public double apply(double baseTotal) {
        DayOfWeek dayOfWeek = LocalDate.now().getDayOfWeek();
        boolean isWeekend = dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;
        return isWeekend ? -(baseTotal * WEEKEND_DISCOUNT_RATE) : 0.0;
    }
}
