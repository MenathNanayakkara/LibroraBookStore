package com.librorabookstore.repository;

import com.librorabookstore.model.Promotion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    @Query("SELECT p FROM Promotion p WHERE " +
            "p.title LIKE %:keyword% OR " +
            "p.description LIKE %:keyword%")
    Page<Promotion> searchPromotions(@Param("keyword") String keyword, Pageable pageable);

    List<Promotion> findByIsActiveTrue();

    List<Promotion> findByStartDateAfterOrEndDateBefore(LocalDate date1, LocalDate date2);

    @Query("SELECT p FROM Promotion p WHERE p.isActive = :active")
    Page<Promotion> findByActiveStatus(@Param("active") boolean active, Pageable pageable);
}
