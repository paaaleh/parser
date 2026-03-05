package com.parser.service;

import com.parser.model.Review;
import com.parser.repository.ReviewRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Сервис парсинга отзывов с метриками производительности
 * 
 * Метрики:
 * - parser.requests.total - общее количество запросов
 * - parser.requests.success - успешные парсинги
 * - parser.requests.failed - ошибки парсинга
 * - parser.parsing.time - время парсинга
 * - parser.db.saves - количество сохранений в БД
 */
@Service
public class ReviewParserService {

    private static final Logger logger = LoggerFactory.getLogger(ReviewParserService.class);

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private MeterRegistry meterRegistry;

    // Метрики
    private final Counter totalRequests;
    private final Counter successfulRequests;
    private final Counter failedRequests;
    private final Counter dbSaves;
    private final Timer parsingTimer;

    public ReviewParserService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        
        // Инициализация метрик
        this.totalRequests = Counter.builder("parser.requests.total")
                .description("Total number of parsing requests")
                .register(meterRegistry);
                
        this.successfulRequests = Counter.builder("parser.requests.success")
                .description("Successful parsing requests")
                .tag("status", "success")
                .register(meterRegistry);
                
        this.failedRequests = Counter.builder("parser.requests.failed")
                .description("Failed parsing requests")
                .tag("status", "failed")
                .register(meterRegistry);
                
        this.dbSaves = Counter.builder("parser.db.saves")
                .description("Number of reviews saved to database")
                .register(meterRegistry);
                
        this.parsingTimer = Timer.builder("parser.parsing.time")
                .description("Time taken to parse reviews")
                .register(meterRegistry);
    }

    /**
     * Парсинг отзывов с измерением времени
     */
    public List<Review> parseReviews(String url, String source) {
        totalRequests.increment();
        
        return parsingTimer.record(() -> {
            try {
                logger.info("Начало парсинга: source={}, url={}", source, url);
                
                List<Review> reviews = new ArrayList<>();
                
                // Выбор парсера в зависимости от источника
                switch (source.toLowerCase()) {
                    case "demo":
                        reviews = parseDemoReviews(url);
                        break;
                    case "aliexpress":
                        reviews = parseAliExpressReviews(url);
                        break;
                    case "ozon":
                        reviews = parseOzonReviews(url);
                        break;
                    case "otzovik":
                        reviews = parseOtzovik Reviews(url);
                        break;
                    default:
                        throw new IllegalArgumentException("Unknown source: " + source);
                }
                
                logger.info("Парсинг завершён: найдено {} отзывов", reviews.size());
                successfulRequests.increment();
                
                return reviews;
                
            } catch (Exception e) {
                logger.error("Ошибка парсинга: {}", e.getMessage(), e);
                failedRequests.increment();
                throw new RuntimeException("Parsing failed", e);
            }
        });
    }

    /**
     * Демо-парсер для тестирования (генерирует тестовые данные)
     */
    private List<Review> parseDemoReviews(String url) {
        List<Review> reviews = new ArrayList<>();
        
        // Генерируем тестовые отзывы
        for (int i = 1; i <= 10; i++) {
            Review review = new Review();
            review.setProductUrl(url);
            review.setSource("demo");
            review.setAuthorName("Пользователь " + i);
            review.setRating((i % 5) + 1);
            review.setReviewText("Это тестовый отзыв номер " + i + ". " +
                "Товар соответствует описанию. Качество хорошее. Рекомендую!");
            review.setReviewDate(LocalDateTime.now().minusDays(i));
            review.setProductTitle("Тестовый товар");
            
            reviews.add(review);
        }
        
        return reviews;
    }

    /**
     * Парсер AliExpress (упрощённая версия)
     */
    private List<Review> parseAliExpressReviews(String url) {
        // Реальный парсинг требует обхода защиты и работы с API
        // Здесь упрощённая демо-версия
        logger.warn("AliExpress parser: используется демо-режим");
        return parseDemoReviews(url);
    }

    /**
     * Парсер Ozon (упрощённая версия)
     */
    private List<Review> parseOzonReviews(String url) {
        logger.warn("Ozon parser: используется демо-режим");
        return parseDemoReviews(url);
    }

    /**
     * Парсер Отзовик (упрощённая версия)
     */
    private List<ReviewsOtzovik(String url) {
        logger.warn("Otzovik parser: используется демо-режим");
        return parseDemoReviews(url);
    }

    /**
     * Сохранение отзывов в БД с метриками
     */
    @Transactional
    public int saveReviews(List<Review> reviews) {
        long startTime = System.nanoTime();
        int savedCount = 0;
        
        try {
            for (Review review : reviews) {
                // Проверка на дубликаты
                boolean exists = reviewRepository.existsByProductUrlAndAuthorNameAndReviewDate(
                    review.getProductUrl(),
                    review.getAuthorName(),
                    review.getReviewDate()
                );
                
                if (!exists) {
                    reviewRepository.save(review);
                    dbSaves.increment();
                    savedCount++;
                }
            }
            
            long duration = System.nanoTime() - startTime;
            logger.info("Сохранено {} отзывов в БД за {} мс", 
                savedCount, TimeUnit.NANOSECONDS.toMillis(duration));
            
            return savedCount;
            
        } catch (Exception e) {
            logger.error("Ошибка сохранения в БД: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Полный цикл: парсинг + сохранение
     */
    public int parseAndSave(String url, String source) {
        List<Review> reviews = parseReviews(url, source);
        return saveReviews(reviews);
    }

    /**
     * Статистика парсинга
     */
    public ParsingStats getStats() {
        return new ParsingStats(
            (long) totalRequests.count(),
            (long) successfulRequests.count(),
            (long) failedRequests.count(),
            (long) dbSaves.count()
        );
    }

    /**
     * Класс для статистики
     */
    public static class ParsingStats {
        public final long totalRequests;
        public final long successfulRequests;
        public final long failedRequests;
        public final long dbSaves;

        public ParsingStats(long totalRequests, long successfulRequests, 
                          long failedRequests, long dbSaves) {
            this.totalRequests = totalRequests;
            this.successfulRequests = successfulRequests;
            this.failedRequests = failedRequests;
            this.dbSaves = dbSaves;
        }

        @Override
        public String toString() {
            return String.format(
                "ParsingStats{total=%d, success=%d, failed=%d, dbSaves=%d}",
                totalRequests, successfulRequests, failedRequests, dbSaves
            );
        }
    }
}
