package com.parser.controller;

import com.parser.model.Review;
import com.parser.repository.ReviewRepository;
import com.parser.service.ReviewParserService;
import io.micrometer.core.annotation.Timed;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST контроллер для управления парсингом
 * 
 * Эндпоинты:
 * - POST /api/parse - запустить парсинг
 * - GET /api/reviews - получить все отзывы
 * - GET /api/reviews/source/{source} - получить отзывы по источнику
 * - GET /api/stats - статистика парсинга
 */
@RestController
@RequestMapping("/api")
public class ParserController {

    @Autowired
    private ReviewParserService parserService;

    @Autowired
    private ReviewRepository reviewRepository;

    /**
     * Запуск парсинга
     * 
     * POST /api/parse
     * Body: {"url": "https://example.com/product", "source": "demo"}
     */
    @PostMapping("/parse")
    @Timed(value = "api.parse", description = "Time to parse reviews")
    public ResponseEntity<?> parseReviews(@RequestBody Map<String, String> request) {
        String url = request.get("url");
        String source = request.getOrDefault("source", "demo");

        if (url == null || url.isEmpty()) {
            return ResponseEntity.badRequest().body(
                Map.of("error", "URL is required")
            );
        }

        try {
            int savedCount = parserService.parseAndSave(url, source);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Parsing completed",
                "savedReviews", savedCount,
                "source", source
            ));
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    /**
     * Получить все отзывы
     * 
     * GET /api/reviews
     */
    @GetMapping("/reviews")
    public ResponseEntity<List<Review>> getAllReviews() {
        List<Review> reviews = reviewRepository.findAll();
        return ResponseEntity.ok(reviews);
    }

    /**
     * Получить отзывы по источнику
     * 
     * GET /api/reviews/source/demo
     */
    @GetMapping("/reviews/source/{source}")
    public ResponseEntity<List<Review>> getReviewsBySource(@PathVariable String source) {
        List<Review> reviews = reviewRepository.findBySource(source);
        return ResponseEntity.ok(reviews);
    }

    /**
     * Статистика парсинга
     * 
     * GET /api/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        ReviewParserService.ParsingStats stats = parserService.getStats();
        long totalReviews = reviewRepository.count();
        
        return ResponseEntity.ok(Map.of(
            "parsingStats", stats,
            "totalReviewsInDb", totalReviews,
            "averageRatingDemo", reviewRepository.averageRatingBySource("demo"),
            "countBySourceDemo", reviewRepository.countBySource("demo")
        ));
    }

    /**
     * Очистка БД (для тестирования)
     * 
     * DELETE /api/reviews
     */
    @DeleteMapping("/reviews")
    public ResponseEntity<?> deleteAllReviews() {
        long count = reviewRepository.count();
        reviewRepository.deleteAll();
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "All reviews deleted",
            "deletedCount", count
        ));
    }
}
