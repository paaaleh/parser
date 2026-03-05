package com.parser.repository;

import com.parser.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Репозиторий для работы с отзывами
 * 
 * Включает индексированные запросы для оптимизации производительности
 */
@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    /**
     * Найти отзывы по источнику (использует индекс idx_source)
     */
    List<Review> findBySource(String source);

    /**
     * Найти отзывы по рейтингу (использует индекс idx_rating)
     */
    List<Review> findByRating(Integer rating);

    /**
     * Найти отзывы за период (использует индекс idx_created_at)
     */
    List<Review> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    /**
     * Подсчёт отзывов по источнику
     */
    @Query("SELECT COUNT(r) FROM Review r WHERE r.source = ?1")
    long countBySource(String source);

    /**
     * Средний рейтинг по источнику
     */
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.source = ?1")
    Double averageRatingBySource(String source);

    /**
     * Проверка существования отзыва по URL (для избежания дубликатов)
     */
    boolean existsByProductUrlAndAuthorNameAndReviewDate(
        String productUrl, String authorName, LocalDateTime reviewDate
    );
}
