package com.librorabookstore.service.impl;

import com.librorabookstore.model.AuditLog;
import com.librorabookstore.model.Book;
import com.librorabookstore.repository.BookRepository;
import com.librorabookstore.service.AuditService;
import com.librorabookstore.service.BookService;
import com.librorabookstore.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BookServiceImpl implements BookService {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuditService auditService;

    @Autowired
    private UserService userService;

    @Override
    public Book saveBook(Book book) {
        Book savedBook = bookRepository.save(book);

        // Log the book creation action (assuming admin is creating books)
        auditService.logAction(AuditLog.UserType.ADMIN, 1L, "System",
                             AuditLog.ActionType.CREATE, "book", savedBook.getId(),
                             savedBook.getTitle(),
                             "Book created: " + savedBook.getTitle() + " by " + savedBook.getAuthor());

        return savedBook;
    }

    @Override
    public Book updateBook(Long id, Book bookDetails) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));

        // Store old values for audit log
        Book oldBook = new Book();
        oldBook.setId(book.getId());
        oldBook.setTitle(book.getTitle());
        oldBook.setAuthor(book.getAuthor());
        oldBook.setPrice(book.getPrice());
        oldBook.setStock(book.getStock());
        oldBook.setCategory(book.getCategory());

        book.setTitle(bookDetails.getTitle());
        book.setAuthor(bookDetails.getAuthor());
        book.setIsbn(bookDetails.getIsbn());
        book.setPrice(bookDetails.getPrice());
        book.setStock(bookDetails.getStock());
        book.setCategory(bookDetails.getCategory());

        // Update additional fields if provided
        if (bookDetails.getDescription() != null) {
            book.setDescription(bookDetails.getDescription());
        }
        if (bookDetails.getCoverImage() != null) {
            book.setCoverImage(bookDetails.getCoverImage());
        }
        if (bookDetails.getPublisher() != null) {
            book.setPublisher(bookDetails.getPublisher());
        }
        if (bookDetails.getPublishedDate() != null) {
            book.setPublishedDate(bookDetails.getPublishedDate());
        }

        Book updatedBook = bookRepository.save(book);

        // Log the book update action (assuming admin is updating books)
        auditService.logAction(AuditLog.UserType.ADMIN, 1L, "System",
                             AuditLog.ActionType.UPDATE, "book", updatedBook.getId(),
                             updatedBook.getTitle(),
                             "Book updated: " + updatedBook.getTitle());

        return updatedBook;
    }

    @Override
    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));

        // Log the book deletion action before deleting (assuming admin is deleting books)
        // Use a valid admin user ID - find the first available admin user
        try {
            // Try to find an admin user to use for audit logging
            com.librorabookstore.model.User adminUser = userService.findFirstAdminUser();
            if (adminUser != null) {
                auditService.logAction(AuditLog.UserType.ADMIN, adminUser.getId(), adminUser.getUsername(),
                                     AuditLog.ActionType.DELETE, "book", book.getId(),
                                     book.getTitle(),
                                     "Book deleted: " + book.getTitle() + " by " + book.getAuthor());
            } else {
                // If no admin user found, try to use the first available user
                List<com.librorabookstore.model.User> allUsers = userService.getAllUsers();
                if (!allUsers.isEmpty()) {
                    com.librorabookstore.model.User fallbackUser = allUsers.get(0);
                    auditService.logAction(AuditLog.UserType.ADMIN, fallbackUser.getId(), fallbackUser.getUsername(),
                                         AuditLog.ActionType.DELETE, "book", book.getId(),
                                         book.getTitle(),
                                         "Book deleted: " + book.getTitle() + " by " + book.getAuthor());
                } else {
                    // If no users found at all, skip audit logging to avoid constraint violation
                    System.out.println("Warning: No users found for audit logging. Skipping audit log for book deletion.");
                }
            }
        } catch (Exception e) {
            // If audit logging fails, don't fail the book deletion
            System.err.println("Failed to log audit action for book deletion: " + e.getMessage());
        }

        bookRepository.delete(book);
    }

    @Override
    public void deleteBook(Long id, Long adminUserId, String adminUsername) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));

        // Log the book deletion action with actual admin information
        auditService.logAction(AuditLog.UserType.ADMIN, adminUserId, adminUsername,
                             AuditLog.ActionType.DELETE, "book", book.getId(),
                             book.getTitle(),
                             "Book deleted: " + book.getTitle() + " by " + book.getAuthor());

        bookRepository.delete(book);
    }

    @Override
    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));
    }

    @Override
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    @Override
    public Page<Book> getBooksPaginated(Pageable pageable) {
        return bookRepository.findAll(pageable);
    }

    @Override
    public List<Book> searchBooks(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return bookRepository.findAll();
        }
        return bookRepository.searchBooks(keyword.trim());
    }

    @Override
    public Page<Book> searchBooks(String keyword, Pageable pageable) {
        return bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(
                keyword, keyword, pageable
        );
    }

    @Override
    public Page<Book> getBooksByFilters(String category, Double minPrice, Double maxPrice, Integer minStock, Pageable pageable) {
        return bookRepository.findBooksByFilters(category, minPrice, maxPrice, minStock, pageable);
    }

    @Override
    public List<Book> getBooksByCategory(String category) {
        return bookRepository.findByCategory(category);
    }

    @Override
    public List<Book> getLowStockBooks(Integer threshold) {
        return bookRepository.findByStockLessThanEqual(threshold);
    }
}
