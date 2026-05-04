package com.taverne.dry.controller;

import com.taverne.dry.model.PaymentRequest;
import com.taverne.dry.service.PaymentCalculationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    private final PaymentCalculationService paymentCalculationService;

    public PaymentController(PaymentCalculationService paymentCalculationService) {
        this.paymentCalculationService = paymentCalculationService;
    }

    @PostMapping("/warrior")
    public ResponseEntity<Double> calculateWarrior(@RequestBody PaymentRequest req) {
        return ResponseEntity.ok(paymentCalculationService.calculateWarrior(req));
    }

    @PostMapping("/mage")
    public ResponseEntity<Double> calculateMage(@RequestBody PaymentRequest req) {
        return ResponseEntity.ok(paymentCalculationService.calculateMage(req));
    }

    @PostMapping("/rogue")
    public ResponseEntity<Double> calculateRogue(@RequestBody PaymentRequest req) {
        return ResponseEntity.ok(paymentCalculationService.calculateRogue(req));
    }
}
