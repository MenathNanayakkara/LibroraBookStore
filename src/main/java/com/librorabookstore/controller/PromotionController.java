package com.librorabookstore.controller;

import com.librorabookstore.model.Promotion;
import com.librorabookstore.service.PromotionApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/promotions")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class PromotionController {

    @Autowired
    private PromotionApplicationService promotionApplicationService;

    /**
     * Get applicable promotions for a list of books
     */
    @PostMapping("/applicable")
    public ResponseEntity<List<Promotion>> getApplicablePromotions(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Long> bookIds = (List<Long>) request.get("bookIds");

            if (bookIds == null || bookIds.isEmpty()) {
                return ResponseEntity.ok(List.of());
            }

            List<Promotion> applicablePromotions = promotionApplicationService.findApplicablePromotions(bookIds);
            return ResponseEntity.ok(applicablePromotions);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Calculate discount for an order
     */
    @PostMapping("/calculate-discount")
    public ResponseEntity<Map<String, Object>> calculateDiscount(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Integer> bookQuantities = (Map<String, Integer>) request.get("bookQuantities");
            @SuppressWarnings("unchecked")
            Map<String, BigDecimal> bookPrices = (Map<String, BigDecimal>) request.get("bookPrices");

            if (bookQuantities == null || bookPrices == null) {
                return ResponseEntity.badRequest().build();
            }

            // Convert String keys to Long
            Map<Long, Integer> bookQuantitiesLong = new HashMap<>();
            Map<Long, BigDecimal> bookPricesLong = new HashMap<>();

            for (Map.Entry<String, Integer> entry : bookQuantities.entrySet()) {
                bookQuantitiesLong.put(Long.parseLong(entry.getKey()), entry.getValue());
            }

            for (Map.Entry<String, BigDecimal> entry : bookPrices.entrySet()) {
                bookPricesLong.put(Long.parseLong(entry.getKey()), entry.getValue());
            }

            BigDecimal totalDiscount = promotionApplicationService.calculateTotalDiscount(
                bookQuantitiesLong, bookPricesLong);

            Map<String, Object> response = new HashMap<>();
            response.put("totalDiscount", totalDiscount);
            response.put("discountAmount", totalDiscount);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get promotion details for a specific book
     */
    @GetMapping("/book/{bookId}")
    public ResponseEntity<Promotion> getBestPromotionForBook(@PathVariable Long bookId) {
        try {
            List<Long> bookIds = List.of(bookId);
            List<Promotion> applicablePromotions = promotionApplicationService.findApplicablePromotions(bookIds);

            Promotion bestPromotion = promotionApplicationService.getBestPromotionForBook(bookId, applicablePromotions);

            if (bestPromotion != null) {
                return ResponseEntity.ok(bestPromotion);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
