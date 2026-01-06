package com.example.golocal.controller;

import com.example.golocal.entity.Promotion;
import com.example.golocal.service.PromotionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/promotions")
public class PromotionController {

    private final PromotionService promotionService;

    public PromotionController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    @PostMapping("/apply")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Double> applyPromotion(@RequestParam String code) {
        try {
            promotionService.applyDiscount(code, 100.0);
            return ResponseEntity.ok(0.0);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(0.0);
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Promotion> createPromotion(
            @RequestParam String code,
            @RequestParam Double discountPercentage,
            @RequestParam LocalDateTime expiryDate) {
        Promotion promotion = promotionService.createPromotion(code, discountPercentage, expiryDate);
        return ResponseEntity.ok(promotion);
    }
}