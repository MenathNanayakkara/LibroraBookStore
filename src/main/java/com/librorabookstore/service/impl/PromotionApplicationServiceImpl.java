package com.librorabookstore.service.impl;

import com.librorabookstore.model.Promotion;
import com.librorabookstore.model.Book;
import com.librorabookstore.service.PromotionApplicationService;
import com.librorabookstore.service.PromotionService;
import com.librorabookstore.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PromotionApplicationServiceImpl implements PromotionApplicationService {

    @Autowired
    private PromotionService promotionService;

    @Autowired
    private BookService bookService;

    @Override
    public List<Promotion> findApplicablePromotions(List<Long> bookIds) {
        List<Promotion> allPromotions = promotionService.getAllPromotions();
        LocalDate today = LocalDate.now();

        return allPromotions.stream()
            .filter(promotion -> isPromotionActive(promotion, today))
            .filter(promotion -> isPromotionApplicableToBooks(promotion, bookIds))
            .collect(Collectors.toList());
    }

    @Override
    public BigDecimal calculateBookDiscount(Book book, List<Promotion> applicablePromotions) {
        // Use the book's stored discount information if available
        if (book.getDiscountPercent() != null && book.getDiscountPercent().compareTo(BigDecimal.ZERO) > 0) {
            return book.getDiscountAmount();
        }

        // Fallback to finding applicable promotions
        if (applicablePromotions.isEmpty()) {
            return BigDecimal.ZERO;
        }

        // Find the best promotion for this book
        Promotion bestPromotion = getBestPromotionForBook(book.getId(), applicablePromotions);

        if (bestPromotion == null) {
            return BigDecimal.ZERO;
        }

        // Calculate discount amount
        BigDecimal discountPercent = bestPromotion.getDiscountPercent();
        BigDecimal discountAmount = book.getPrice().multiply(discountPercent.divide(new BigDecimal("100")));

        return discountAmount;
    }

    @Override
    public BigDecimal calculateTotalDiscount(Map<Long, Integer> bookQuantities, Map<Long, BigDecimal> bookPrices) {
        BigDecimal totalDiscount = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : bookQuantities.entrySet()) {
            Long bookId = entry.getKey();
            Integer quantity = entry.getValue();
            BigDecimal bookPrice = bookPrices.get(bookId);

            if (bookPrice != null) {
                // Get the book with its discount information
                Book book = bookService.getBookById(bookId);
                if (book != null) {
                    BigDecimal bookDiscount = book.getDiscountAmount();
                    BigDecimal totalBookDiscount = bookDiscount.multiply(new BigDecimal(quantity));
                    totalDiscount = totalDiscount.add(totalBookDiscount);
                } else {
                    // Fallback to old logic if book not found
                    List<Long> bookIds = new ArrayList<>(bookQuantities.keySet());
                    List<Promotion> applicablePromotions = findApplicablePromotions(bookIds);

                    Book tempBook = new Book();
                    tempBook.setId(bookId);
                    tempBook.setPrice(bookPrice);

                    BigDecimal bookDiscount = calculateBookDiscount(tempBook, applicablePromotions);
                    BigDecimal totalBookDiscount = bookDiscount.multiply(new BigDecimal(quantity));
                    totalDiscount = totalDiscount.add(totalBookDiscount);
                }
            }
        }

        return totalDiscount;
    }

    @Override
    public Promotion getBestPromotionForBook(Long bookId, List<Promotion> applicablePromotions) {
        // First check if the book has a direct promotion assigned
        Book book = bookService.getBookById(bookId);
        if (book != null && book.getPromotionId() != null) {
            return applicablePromotions.stream()
                .filter(promotion -> promotion.getId().equals(book.getPromotionId()))
                .findFirst()
                .orElse(null);
        }

        // Fallback to the old logic for target_books
        return applicablePromotions.stream()
            .filter(promotion -> isPromotionApplicableToBook(promotion, bookId))
            .max(Comparator.comparing(Promotion::getDiscountPercent))
            .orElse(null);
    }

    private boolean isPromotionActive(Promotion promotion, LocalDate today) {
        return promotion.isActive() &&
               !today.isBefore(promotion.getStartDate()) &&
               !today.isAfter(promotion.getEndDate());
    }

    private boolean isPromotionApplicableToBooks(Promotion promotion, List<Long> bookIds) {
        // Check if promotion is for a specific book
        if (promotion.getBookId() != null) {
            return bookIds.contains(promotion.getBookId());
        }

        // Fallback to target_books logic for backward compatibility
        if (promotion.getTargetBooks() == null || promotion.getTargetBooks().trim().isEmpty()) {
            return true;
        }

        try {
            // Parse target books JSON array
            String targetBooksJson = promotion.getTargetBooks().trim();
            if (targetBooksJson.startsWith("[") && targetBooksJson.endsWith("]")) {
                // Remove brackets and split by comma
                String bookIdsStr = targetBooksJson.substring(1, targetBooksJson.length() - 1);
                if (bookIdsStr.trim().isEmpty()) {
                    return true; // Empty array means all books
                }

                String[] targetBookIds = bookIdsStr.split(",");
                Set<Long> targetBookIdSet = Arrays.stream(targetBookIds)
                    .map(String::trim)
                    .map(Long::parseLong)
                    .collect(Collectors.toSet());

                // Check if any of the order books are in the target books
                return bookIds.stream().anyMatch(targetBookIdSet::contains);
            }
        } catch (Exception e) {
            // If parsing fails, assume promotion applies to all books
            return true;
        }

        return true;
    }

    private boolean isPromotionApplicableToBook(Promotion promotion, Long bookId) {
        // Check if promotion is for a specific book
        if (promotion.getBookId() != null) {
            return promotion.getBookId().equals(bookId);
        }

        // Fallback to target_books logic for backward compatibility
        if (promotion.getTargetBooks() == null || promotion.getTargetBooks().trim().isEmpty()) {
            return true;
        }

        try {
            // Parse target books JSON array
            String targetBooksJson = promotion.getTargetBooks().trim();
            if (targetBooksJson.startsWith("[") && targetBooksJson.endsWith("]")) {
                // Remove brackets and split by comma
                String bookIdsStr = targetBooksJson.substring(1, targetBooksJson.length() - 1);
                if (bookIdsStr.trim().isEmpty()) {
                    return true; // Empty array means all books
                }

                String[] targetBookIds = bookIdsStr.split(",");
                Set<Long> targetBookIdSet = Arrays.stream(targetBookIds)
                    .map(String::trim)
                    .map(Long::parseLong)
                    .collect(Collectors.toSet());

                return targetBookIdSet.contains(bookId);
            }
        } catch (Exception e) {
            // If parsing fails, assume promotion applies to all books
            return true;
        }

        return true;
    }

    /**
     * Update book discounts based on active promotions
     */
    public void updateBookDiscounts() {
        List<Promotion> activePromotions = promotionService.getAllPromotions().stream()
            .filter(promotion -> isPromotionActive(promotion, LocalDate.now()))
            .collect(Collectors.toList());

        for (Promotion promotion : activePromotions) {
            if (promotion.getBookId() != null) {
                // Single book promotion
                Book book = bookService.getBookById(promotion.getBookId());
                if (book != null) {
                    book.setPromotionId(promotion.getId());
                    book.setDiscountPercent(promotion.getDiscountPercent());
                    book.setDiscountedPrice(calculateDiscountedPrice(book.getPrice(), promotion.getDiscountPercent()));
                    bookService.saveBook(book);
                }
            } else if (promotion.getTargetBooks() != null && !promotion.getTargetBooks().trim().isEmpty()) {
                // Multiple books promotion (backward compatibility)
                updateBooksFromTargetBooks(promotion);
            }
        }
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
                            Book book = bookService.getBookById(bookId);
                            if (book != null) {
                                book.setPromotionId(promotion.getId());
                                book.setDiscountPercent(promotion.getDiscountPercent());
                                book.setDiscountedPrice(calculateDiscountedPrice(book.getPrice(), promotion.getDiscountPercent()));
                                book.setDiscountApplied(true);
                                bookService.saveBook(book);
                            }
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

    private BigDecimal calculateDiscountedPrice(BigDecimal originalPrice, BigDecimal discountPercent) {
        if (discountPercent == null || discountPercent.compareTo(BigDecimal.ZERO) == 0) {
            return originalPrice;
        }
        return originalPrice.multiply(BigDecimal.ONE.subtract(discountPercent.divide(new BigDecimal("100"))));
    }
}
