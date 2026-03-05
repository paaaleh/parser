package com.parser.benchmark;

import com.parser.model.Review;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * JMH Бенчмарки для анализа производительности парсинга
 * 
 * Тесты:
 * - Создание объектов Review
 * - Обработка списков (for vs Stream)
 * - Фильтрация отзывов
 * - Параллельная обработка
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@State(Scope.Thread)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
public class ParserBenchmark {

    @Param({"100", "1000", "10000"})
    private int reviewCount;

    private List<Review> reviews;

    @Setup
    public void setup() {
        reviews = new ArrayList<>();
        for (int i = 0; i < reviewCount; i++) {
            Review review = new Review();
            review.setProductUrl("https://example.com/product/" + i);
            review.setSource("demo");
            review.setAuthorName("User" + i);
            review.setRating((i % 5) + 1);
            review.setReviewText("Review text " + i);
            review.setReviewDate(LocalDateTime.now().minusDays(i % 30));
            review.setProductTitle("Product " + i);
            reviews.add(review);
        }
    }

    /**
     * Бенчмарк: создание Review объектов
     */
    @Benchmark
    public List<Review> createReviews() {
        List<Review> result = new ArrayList<>(reviewCount);
        for (int i = 0; i < reviewCount; i++) {
            Review review = new Review();
            review.setProductUrl("https://example.com/product/" + i);
            review.setSource("demo");
            review.setAuthorName("User" + i);
            review.setRating((i % 5) + 1);
            review.setReviewText("Review text " + i);
            review.setReviewDate(LocalDateTime.now());
            review.setProductTitle("Product " + i);
            result.add(review);
        }
        return result;
    }

    /**
     * Бенчмарк: фильтрация через for loop
     */
    @Benchmark
    public List<Review> filterWithForLoop() {
        List<Review> result = new ArrayList<>();
        for (Review review : reviews) {
            if (review.getRating() >= 4) {
                result.add(review);
            }
        }
        return result;
    }

    /**
     * Бенчмарк: фильтрация через Stream API
     */
    @Benchmark
    public List<Review> filterWithStream() {
        return reviews.stream()
                .filter(r -> r.getRating() >= 4)
                .collect(Collectors.toList());
    }

    /**
     * Бенчмарк: параллельная фильтрация через Parallel Stream
     */
    @Benchmark
    public List<Review> filterWithParallelStream() {
        return reviews.parallelStream()
                .filter(r -> r.getRating() >= 4)
                .collect(Collectors.toList());
    }

    /**
     * Бенчмарк: подсчёт среднего рейтинга (for loop)
     */
    @Benchmark
    public double calculateAverageRatingForLoop() {
        int sum = 0;
        for (Review review : reviews) {
            sum += review.getRating();
        }
        return (double) sum / reviews.size();
    }

    /**
     * Бенчмарк: подсчёт среднего рейтинга (Stream)
     */
    @Benchmark
    public double calculateAverageRatingStream() {
        return reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
    }

    /**
     * Запуск бенчмарков
     */
    public static void main(String[] args) throws Exception {
        Options opt = new OptionsBuilder()
                .include(ParserBenchmark.class.getSimpleName())
                .forks(1)
                .build();

        new Runner(opt).run();
    }
}
