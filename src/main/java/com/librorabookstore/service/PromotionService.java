package com.librorabookstore.service;

import com.librorabookstore.model.Promotion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

public interface PromotionService {

    Promotion savePromotion(Promotion promotion);

    Promotion updatePromotion(Long id, Promotion promotionDetails);

    void deletePromotion(Long id);

    Promotion getPromotionById(Long id);

    List<Promotion> getAllPromotions();

    Page<Promotion> getPromotionsPaginated(Pageable pageable);

    List<Promotion> getActivePromotions();

    Page<Promotion> getPromotionsByStatus(boolean active, Pageable pageable);

    Page<Promotion> searchPromotions(String keyword, Pageable pageable);

    boolean isPromotionOverlapping(Promotion newPromotion, Long idToExclude);

    boolean isPromotionOverlappingForBooks(Promotion newPromotion, Long idToExclude);

    void incrementClickCount(Long id);

    void updateConversionRate(Long id, Double conversionRate);
}
