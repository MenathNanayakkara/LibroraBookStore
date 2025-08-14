package com.librorabookstore.service;

import com.librorabookstore.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface BookService {

    Book saveBook(Book book);

    Book updateBook(Long id, Book bookDetails);

    void deleteBook(Long id);

    void deleteBook(Long id, Long adminUserId, String adminUsername);

    Book getBookById(Long id);

    List<Book> getAllBooks();

    Page<Book> getBooksPaginated(Pageable pageable);

    List<Book> searchBooks(String keyword);

    Page<Book> searchBooks(String keyword, Pageable pageable);

    Page<Book> getBooksByFilters(String category, Double minPrice, Double maxPrice, Integer minStock, Pageable pageable);

    List<Book> getBooksByCategory(String category);

    List<Book> getLowStockBooks(Integer threshold);
}
