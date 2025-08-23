package com.librorabookstore.service;

import com.librorabookstore.model.Book;
import com.librorabookstore.model.Promotion;
import java.util.List;

public interface BookDiscountService {

    /**
     * Update all book discounts based on active promotions
     */
    void updateAllBookDiscounts();

    /**
     * Update discount for a specific book
     * @param bookId The book ID
     * @param promotionId The promotion ID to apply
     */
    void updateBookDiscount(Long bookId, Long promotionId);

    /**
     * Remove discount from a specific book
     * @param bookId The book ID
     */
    void removeBookDiscount(Long bookId);

    /**
     * Get books with active discounts
     * @return List of books with discounts
     */
    List<Book> getBooksWithDiscounts();

    /**
     * Calculate and update discounted price for a book
     * @param book The book to update
     */
    void calculateAndUpdateDiscountedPrice(Book book);
}
