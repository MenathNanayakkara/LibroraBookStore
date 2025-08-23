package com.librorabookstore.controller;

import com.librorabookstore.model.Book;
import com.librorabookstore.service.BookDiscountService;
import com.librorabookstore.service.impl.PromotionApplicationServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/book-discounts")
@CrossOrigin(origins = "http://localhost:5173")
public class BookDiscountController {

    @Autowired
    private BookDiscountService bookDiscountService;

    @Autowired
    private PromotionApplicationServiceImpl promotionApplicationService;

    /**
     * Update all book discounts based on active promotions
     */
    @PostMapping("/update-all")
    public ResponseEntity<Map<String, Object>> updateAllBookDiscounts() {
        try {
            promotionApplicationService.updateBookDiscounts();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "All book discounts updated successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Update discount for a specific book
     */
    @PostMapping("/update/{bookId}")
    public ResponseEntity<Map<String, Object>> updateBookDiscount(
            @PathVariable Long bookId,
            @RequestParam Long promotionId) {
        try {
            bookDiscountService.updateBookDiscount(bookId, promotionId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Book discount updated successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Remove discount from a specific book
     */
    @DeleteMapping("/remove/{bookId}")
    public ResponseEntity<Map<String, Object>> removeBookDiscount(@PathVariable Long bookId) {
        try {
            bookDiscountService.removeBookDiscount(bookId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Book discount removed successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get books with active discounts
     */
    @GetMapping("/books-with-discounts")
    public ResponseEntity<List<Book>> getBooksWithDiscounts() {
        try {
            List<Book> books = bookDiscountService.getBooksWithDiscounts();
            return ResponseEntity.ok(books);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Calculate discount for a specific book
     */
    @PostMapping("/calculate/{bookId}")
    public ResponseEntity<Map<String, Object>> calculateBookDiscount(@PathVariable Long bookId) {
        try {
            Book book = bookDiscountService.getBooksWithDiscounts().stream()
                .filter(b -> b.getId().equals(bookId))
                .findFirst()
                .orElse(null);

            Map<String, Object> response = new HashMap<>();
            if (book != null) {
                response.put("bookId", book.getId());
                response.put("originalPrice", book.getPrice());
                response.put("discountPercent", book.getDiscountPercent());
                response.put("discountedPrice", book.getDiscountedPrice());
                response.put("discountAmount", book.getDiscountAmount());
            } else {
                response.put("message", "No discount found for this book");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
