package com.librorabookstore.repository;

import com.librorabookstore.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    @Query("SELECT b FROM Book b WHERE " +
            "b.title LIKE %:keyword% OR " +
            "b.author LIKE %:keyword% OR " +
            "b.category LIKE %:keyword%")
    List<Book> searchBooks(@Param("keyword") String keyword);

    @Query("SELECT b FROM Book b WHERE " +
            "(:category IS NULL OR b.category = :category) AND " +
            "(:minPrice IS NULL OR b.price >= :minPrice) AND " +
            "(:maxPrice IS NULL OR b.price <= :maxPrice) AND " +
            "(:minStock IS NULL OR b.stock >= :minStock)")
    Page<Book> findBooksByFilters(@Param("category") String category,
                                  @Param("minPrice") Double minPrice,
                                  @Param("maxPrice") Double maxPrice,
                                  @Param("minStock") Integer minStock,
                                  Pageable pageable);

    List<Book> findByCategory(String category);

    List<Book> findByStockLessThanEqual(Integer stockThreshold);

    Page<Book> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(
            String title, String author, Pageable pageable);

    Page<Book> findByCategoryAndPriceBetweenAndStockGreaterThanEqual(
            String category, Double minPrice, Double maxPrice, Integer minStock, Pageable pageable);

}
