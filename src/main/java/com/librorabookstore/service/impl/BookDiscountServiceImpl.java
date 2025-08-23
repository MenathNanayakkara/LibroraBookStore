package com.librorabookstore.service.impl;

import com.librorabookstore.model.Book;
import com.librorabookstore.model.Promotion;
import com.librorabookstore.service.BookDiscountService;
import com.librorabookstore.service.BookService;
import com.librorabookstore.service.PromotionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookDiscountServiceImpl implements BookDiscountService {

    @Autowired
    private BookService bookService;

    @Autowired
    @Lazy
    private PromotionService promotionService;

    @Override
    public void updateAllBookDiscounts() {
        List<Promotion> activePromotions = promotionService.getAllPromotions().stream()
            .filter(promotion -> isPromotionActive(promotion))
            .collect(Collectors.toList());

        // First, clear all existing discounts
        List<Book> allBooks = bookService.getAllBooks();
        for (Book book : allBooks) {
            if (book.getPromotionId() != null) {
                book.setPromotionId(null);
                book.setDiscountPercent(BigDecimal.ZERO);
                book.setDiscountedPrice(book.getPrice());
                book.setDiscountApplied(false);
                bookService.saveBook(book);
            }
        }

        // Apply new discounts
        for (Promotion promotion : activePromotions) {
            if (promotion.getBookId() != null) {
                // Single book promotion
                updateBookDiscount(promotion.getBookId(), promotion.getId());
            } else if (promotion.getTargetBooks() != null && !promotion.getTargetBooks().trim().isEmpty()) {
                // Multiple books promotion (backward compatibility)
                updateBooksFromTargetBooks(promotion);
            }
        }
    }

    @Override
    public void updateBookDiscount(Long bookId, Long promotionId) {
        Book book = bookService.getBookById(bookId);
        Promotion promotion = promotionService.getPromotionById(promotionId);

        if (book != null && promotion != null && isPromotionActive(promotion)) {
            book.setPromotionId(promotionId);
            book.setDiscountPercent(promotion.getDiscountPercent());
            calculateAndUpdateDiscountedPrice(book);
            bookService.saveBook(book);
        }
    }

    @Override
    public void removeBookDiscount(Long bookId) {
        Book book = bookService.getBookById(bookId);
        if (book != null) {
            book.setPromotionId(null);
            book.setDiscountPercent(BigDecimal.ZERO);
            book.setDiscountedPrice(book.getPrice());
            book.setDiscountApplied(false);
            bookService.saveBook(book);
        }
    }

    @Override
    public List<Book> getBooksWithDiscounts() {
        return bookService.getAllBooks().stream()
            .filter(book -> book.getPromotionId() != null && book.getDiscountPercent().compareTo(BigDecimal.ZERO) > 0)
            .collect(Collectors.toList());
    }

    @Override
    public void calculateAndUpdateDiscountedPrice(Book book) {
        if (book.getDiscountPercent() != null && book.getDiscountPercent().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal discountAmount = book.getPrice().multiply(book.getDiscountPercent().divide(new BigDecimal("100")));
            book.setDiscountedPrice(book.getPrice().subtract(discountAmount));
            book.setDiscountApplied(true);
        } else {
            book.setDiscountedPrice(book.getPrice());
            book.setDiscountApplied(false);
        }
    }

    private boolean isPromotionActive(Promotion promotion) {
        LocalDate today = LocalDate.now();
        return promotion.isActive() &&
               !today.isBefore(promotion.getStartDate()) &&
               !today.isAfter(promotion.getEndDate());
    }

    private void updateBooksFromTargetBooks(Promotion promotion) {
        try {
            String targetBooksJson = promotion.getTargetBooks().trim();
            if (targetBooksJson.startsWith("[") && targetBooksJson.endsWith("]")) {
                String bookIdsStr = targetBooksJson.substring(1, targetBooksJson.length() - 1);
                if (!bookIdsStr.trim().isEmpty()) {
                    String[] targetBookIds = bookIdsStr.split(",");
                    for (String bookIdStr : targetBookIds) {
                        try {
                            Long bookId = Long.parseLong(bookIdStr.trim());
                            updateBookDiscount(bookId, promotion.getId());
                        } catch (NumberFormatException e) {
                            // Skip invalid book ID
                        }
                    }
                }
            }
        } catch (Exception e) {
            // Skip invalid target_books format
        }
    }
}
