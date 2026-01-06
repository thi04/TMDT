package com.example.golocal.service;

import com.example.golocal.entity.Booking;
import com.example.golocal.entity.Promotion;
import com.example.golocal.repository.PromotionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class PromotionService {

    private final PromotionRepository promotionRepository;

    public PromotionService(PromotionRepository promotionRepository) {
        this.promotionRepository = promotionRepository;
    }

    public Double applyDiscount(String code, Double originalCost) {
        Optional<Promotion> promotionOpt = promotionRepository.findByCode(code);
        Promotion promotion = promotionOpt.orElseThrow(() -> new RuntimeException("Invalid promotion code"));

        if (promotion.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Promotion code has expired");
        }

        if (promotion.getDiscountPercentage() < 0.0 || promotion.getDiscountPercentage() > 100.0) {
            throw new RuntimeException("Invalid discount percentage");
        }

        double discountAmount = originalCost * (promotion.getDiscountPercentage() / 100.0);
        return originalCost - discountAmount;
    }

    public Promotion createPromotion(String code, Double discountPercentage, LocalDateTime expiryDate) {
        if (discountPercentage < 0.0 || discountPercentage > 100.0) {
            throw new RuntimeException("Discount percentage must be between 0 and 100");
        }
        Promotion promotion = new Promotion();
        promotion.setCode(code);
        promotion.setDiscountPercentage(discountPercentage);
        promotion.setExpiryDate(expiryDate);
        return promotionRepository.save(promotion);
    }
}