package com.librorabookstore.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.librorabookstore.model.Promotion;
import com.librorabookstore.repository.PromotionRepository;
import com.librorabookstore.service.PromotionService;
import com.librorabookstore.service.AuditService;
import com.librorabookstore.service.BookDiscountService;
import com.librorabookstore.model.AuditLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(rollbackFor = Exception.class)
public class PromotionServiceImpl implements PromotionService {

    private static final Logger logger = LoggerFactory.getLogger(PromotionServiceImpl.class);

    @Autowired
    private PromotionRepository promotionRepository;

    @Autowired
    private AuditService auditService;

    @Autowired
    @Lazy
    private BookDiscountService bookDiscountService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Promotion savePromotion(Promotion promotion) {
        logger.info("Saving promotion: {}", promotion);
        try {
            // validatePromotionDates(promotion); // Temporarily disabled

            // Check for overlapping campaigns on the same books
            if (isPromotionOverlappingForBooks(promotion, null)) {
                throw new IllegalArgumentException("Cannot create promotion: Another active campaign is already running for the same books during this time period.");
            }

            // Set default values if not provided
            if (promotion.getClickCount() == null) {
                promotion.setClickCount(0L);
            }
            if (promotion.getConversionRate() == null) {
                promotion.setConversionRate(0.0);
            }
            if (promotion.getCreatedBy() == null || promotion.getCreatedBy().trim().isEmpty()) {
                promotion.setCreatedBy("admin");
            }

            Promotion saved = promotionRepository.save(promotion);
            // Force flush to ensure immediate persistence
            promotionRepository.flush();

            // Update book discounts after promotion is created
            try {
                logger.info("Updating book discounts for new promotion ID: {}", saved.getId());
                bookDiscountService.updateAllBookDiscounts();
                logger.info("Book discounts updated successfully for new promotion ID: {}", saved.getId());
            } catch (Exception e) {
                logger.error("Failed to update book discounts for new promotion ID {}: {}", saved.getId(), e.getMessage(), e);
                // Don't fail the promotion creation if book discount update fails
            }

            // Log the promotion creation action (disabled for stability)
            // try {
            //     String auditDetails = String.format(
            //         "Marketing campaign created: '%s' (Discount: %s%%, Start: %s, End: %s, Active: %s)",
            //         saved.getTitle(),
            //         saved.getDiscountPercent(),
            //         saved.getStartDate(),
            //         saved.getEndDate(),
            //         saved.isActive()
            //     );
            //
            //     auditService.logAction(AuditLog.UserType.ADMIN, null, saved.getCreatedBy(),
            //                          AuditLog.ActionType.CREATE, "marketing_campaign", saved.getId(),
            //                          saved.getTitle(),
            //                          auditDetails);
            // } catch (Exception auditException) {
            //     logger.warn("Failed to log audit action: {}", auditException.getMessage());
            // }

            logger.info("Promotion saved successfully with ID: {}", saved.getId());
            return saved;
        } catch (Exception e) {
            logger.error("Error saving promotion: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to save promotion: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Promotion updatePromotion(Long id, Promotion promotionDetails) {
        logger.info("Updating promotion with ID: {}", id);
        try {
        Promotion existingPromotion = promotionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Promotion not found with id: " + id));

            // Check for overlapping campaigns on the same books (excluding current promotion)
            if (isPromotionOverlappingForBooks(promotionDetails, id)) {
                throw new IllegalArgumentException("Cannot update promotion: Another active campaign is already running for the same books during this time period.");
            }

            // Update fields
        existingPromotion.setTitle(promotionDetails.getTitle());
        existingPromotion.setDescription(promotionDetails.getDescription());
        existingPromotion.setDiscountPercent(promotionDetails.getDiscountPercent());
        existingPromotion.setStartDate(promotionDetails.getStartDate());
        existingPromotion.setEndDate(promotionDetails.getEndDate());
            existingPromotion.setTargetBooks(promotionDetails.getTargetBooks());
            existingPromotion.setBannerImage(promotionDetails.getBannerImage());

            validatePromotionDates(existingPromotion);

        Promotion updated = promotionRepository.save(existingPromotion);

            // Update book discounts after promotion is updated
            try {
                logger.info("Updating book discounts for promotion ID: {}", id);
                bookDiscountService.updateAllBookDiscounts();
                logger.info("Book discounts updated successfully for promotion ID: {}", id);
            } catch (Exception e) {
                logger.error("Failed to update book discounts for promotion ID {}: {}", id, e.getMessage(), e);
                // Don't fail the promotion update if book discount update fails
            }

            // Log the promotion update action (temporarily disabled)
            // try {
            //     String auditDetails = String.format(
            //         "Marketing campaign updated: '%s' (Discount: %s%%, Start: %s, End: %s, Active: %s)",
            //         updated.getTitle(),
            //         updated.getDiscountPercent(),
            //         updated.getStartDate(),
            //         updated.getEndDate(),
            //         updated.isActive()
            //     );
            //
            //     auditService.logAction(AuditLog.UserType.ADMIN, null, updated.getCreatedBy(),
            //                          AuditLog.ActionType.UPDATE, "marketing_campaign", updated.getId(),
            //                          updated.getTitle(),
            //                          auditDetails);
            // } catch (Exception auditException) {
            //     logger.warn("Failed to log audit action: {}", auditException.getMessage());
            // }

            logger.info("Promotion updated successfully with ID: {}", id);
        return updated;
        } catch (Exception e) {
            logger.error("Error updating promotion: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to update promotion: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePromotion(Long id) {
        logger.info("Deleting promotion with ID: {}", id);
        try {
        Promotion promotion = promotionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Promotion not found with id: " + id));

            promotionRepository.deleteById(id);

            // Log the promotion deletion action (disabled for stability)
            // try {
            //     auditService.logAction(AuditLog.UserType.ADMIN, null, promotion.getCreatedBy(),
            //                          AuditLog.ActionType.DELETE, "marketing_campaign", id,
            //                          promotion.getTitle(),
            //                          "Marketing campaign deleted");
            // } catch (Exception auditException) {
            //     logger.warn("Failed to log audit action: {}", auditException.getMessage());
            // }

            logger.info("Promotion deleted successfully with ID: {}", id);
        } catch (Exception e) {
            logger.error("Error deleting promotion: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to delete promotion: " + e.getMessage(), e);
        }
    }

    @Override
    public Promotion getPromotionById(Long id) {
        return promotionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Promotion not found with id: " + id));
    }

    @Override
    public List<Promotion> getAllPromotions() {
        return promotionRepository.findAll();
    }

    @Override
    public Page<Promotion> getPromotionsPaginated(Pageable pageable) {
        return promotionRepository.findAll(pageable);
    }

    @Override
    public List<Promotion> getActivePromotions() {
        return promotionRepository.findByIsActiveTrue();
    }

    @Override
    public Page<Promotion> getPromotionsByStatus(boolean active, Pageable pageable) {
        return promotionRepository.findByActiveStatus(active, pageable);
    }

    @Override
    public Page<Promotion> searchPromotions(String keyword, Pageable pageable) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return promotionRepository.findAll(pageable);
        }
        return promotionRepository.searchPromotions(keyword.trim(), pageable);
    }

    @Override
    public boolean isPromotionOverlapping(Promotion newPromotion, Long idToExclude) {
        List<Promotion> allPromotions = promotionRepository.findAll();

        if (idToExclude != null) {
            allPromotions = allPromotions.stream()
                    .filter(p -> !p.getId().equals(idToExclude))
                    .collect(Collectors.toList());
        }

        for (Promotion existing : allPromotions) {
            if (datesOverlap(newPromotion.getStartDate(), newPromotion.getEndDate(),
                    existing.getStartDate(), existing.getEndDate())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isPromotionOverlappingForBooks(Promotion newPromotion, Long idToExclude) {
        List<Promotion> allPromotions = promotionRepository.findAll();

        if (idToExclude != null) {
            allPromotions = allPromotions.stream()
                    .filter(p -> !p.getId().equals(idToExclude))
                    .collect(Collectors.toList());
        }

        for (Promotion existing : allPromotions) {
            // Check if dates overlap
            if (datesOverlap(newPromotion.getStartDate(), newPromotion.getEndDate(),
                    existing.getStartDate(), existing.getEndDate())) {

                // Check if they target the same books
                if (targetSameBooks(newPromotion, existing)) {
                    logger.warn("Found overlapping promotion for same books: {} and {}",
                               newPromotion.getTitle(), existing.getTitle());
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void incrementClickCount(Long id) {
        Promotion promotion = promotionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Promotion not found with id: " + id));

        promotion.setClickCount(promotion.getClickCount() + 1);
        promotionRepository.save(promotion);
        logger.info("Click count incremented for promotion ID: {}", id);
    }

    @Override
    public void updateConversionRate(Long id, Double conversionRate) {
        Promotion promotion = promotionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Promotion not found with id: " + id));

        promotion.setConversionRate(conversionRate);
        promotionRepository.save(promotion);
        logger.info("Conversion rate updated for promotion ID: {}, new rate: {}", id, conversionRate);
    }

    private void validatePromotionDates(Promotion promotion) {
        if (promotion.getStartDate() == null || promotion.getEndDate() == null) {
            throw new IllegalArgumentException("Start date and end date are required");
        }

        if (promotion.getEndDate().isBefore(promotion.getStartDate())) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }

        // Allow past dates for existing promotions (for updates)
        // Only validate for new promotions - be more lenient with dates
        if (promotion.getId() == null && promotion.getStartDate().isBefore(LocalDate.now().minusDays(30))) {
            throw new IllegalArgumentException("Start date cannot be more than 30 days in the past for new promotions");
        }
    }

    private boolean datesOverlap(LocalDate start1, LocalDate end1, LocalDate start2, LocalDate end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }

    private boolean targetSameBooks(Promotion promotion1, Promotion promotion2) {
        // If both have null targetBooks, they target all books (conflict)
        if (promotion1.getTargetBooks() == null && promotion2.getTargetBooks() == null) {
            return true;
        }

        // If one targets all books (null) and the other targets specific books, they conflict
        if (promotion1.getTargetBooks() == null || promotion2.getTargetBooks() == null) {
            return true;
        }

        // If both target specific books, check for overlap
        try {
            // Parse JSON arrays of book IDs
            List<Integer> books1 = parseTargetBooks(promotion1.getTargetBooks());
            List<Integer> books2 = parseTargetBooks(promotion2.getTargetBooks());

            // Check if there's any overlap in target books
            return books1.stream().anyMatch(books2::contains);
        } catch (Exception e) {
            logger.warn("Error parsing target books for conflict check: {}", e.getMessage());
            // If parsing fails, assume they might conflict
            return true;
        }
    }

    private List<Integer> parseTargetBooks(String targetBooksJson) {
        if (targetBooksJson == null || targetBooksJson.trim().isEmpty()) {
            return new ArrayList<>();
        }

        try {
            // Parse JSON array and convert to List<Integer>
            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(targetBooksJson);

            if (jsonNode.isArray()) {
                List<Integer> bookIds = new ArrayList<>();
                for (JsonNode node : jsonNode) {
                    if (node.isNumber()) {
                        bookIds.add(node.asInt());
                    }
                }
                return bookIds;
            }
        } catch (Exception e) {
            logger.warn("Failed to parse target books JSON: {}", targetBooksJson, e);
        }

        return new ArrayList<>();
    }
}
