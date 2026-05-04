package com.taverne.dry.service;

import com.taverne.dry.model.PaymentRequest;
import org.springframework.stereotype.Service;

@Service
public class PaymentCalculationService {

    private static final double KING_TAX_RATE = 0.05;
    private static final double WARRIOR_SURCHARGE = 2.0;

    public double calculateWarrior(PaymentRequest request) {
        return calculateBaseWithTax(request) + WARRIOR_SURCHARGE;
    }

    public double calculateMage(PaymentRequest request) {
        return calculateBaseAmount(request);
    }

    public double calculateRogue(PaymentRequest request) {
        return calculateBaseWithTax(request);
    }

    private double calculateBaseWithTax(PaymentRequest request) {
        double base = calculateBaseAmount(request);
        return base + (base * KING_TAX_RATE);
    }

    private double calculateBaseAmount(PaymentRequest request) {
        return request.getPrice() * request.getQuantity();
    }
}
