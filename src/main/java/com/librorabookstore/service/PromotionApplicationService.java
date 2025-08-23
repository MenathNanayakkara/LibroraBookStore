package com.librorabookstore.service;

import com.librorabookstore.model.Promotion;
import com.librorabookstore.model.Book;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface PromotionApplicationService {

    /**
     * Find applicable promotions for a list of books
     * @param bookIds List of book IDs in the order
     * @return List of applicable promotions
     */
    List<Promotion> findApplicablePromotions(List<Long> bookIds);

    /**
     * Calculate discount for a specific book based on applicable promotions
     * @param book The book to calculate discount for
     * @param applicablePromotions List of promotions that apply to this book
     * @return The discount amount
     */
    BigDecimal calculateBookDiscount(Book book, List<Promotion> applicablePromotions);

    /**
     * Calculate total discount for an order
     * @param bookQuantities Map of book ID to quantity
     * @param bookPrices Map of book ID to price
     * @return Total discount amount
     */
    BigDecimal calculateTotalDiscount(Map<Long, Integer> bookQuantities, Map<Long, BigDecimal> bookPrices);

    /**
     * Get the best promotion for a specific book
     * @param bookId The book ID
     * @param applicablePromotions List of applicable promotions
     * @return The best promotion or null if none apply
     */
    Promotion getBestPromotionForBook(Long bookId, List<Promotion> applicablePromotions);
}
