package com.parser.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Модель отзыва
 * 
 * Хранит информацию:
 * - Текст отзыва
 * - Рейтинг (1-5)
 * - Имя автора
 * - Дату публикации
 * - Источник (AliExpress, Ozon, Отзовик)
 */
@Entity
@Table(name = "reviews", indexes = {
    @Index(name = "idx_source", columnList = "source"),
    @Index(name = "idx_rating", columnList = "rating"),
    @Index(name = "idx_created_at", columnList = "created_at")
})
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_url", nullable = false, length = 1000)
    private String productUrl;

    @Column(name = "source", nullable = false, length = 50)
    private String source; // aliexpress, ozon, otzovik

    @Column(name = "author_name", length = 255)
    private String authorName;

    @Column(name = "rating", nullable = false)
    private Integer rating; // 1-5

    @Column(name = "review_text", columnDefinition = "TEXT")
    private String reviewText;

    @Column(name = "review_date")
    private LocalDateTime reviewDate;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "product_title", length = 500)
    private String productTitle;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // Constructors
    public Review() {
    }

    public Review(String productUrl, String source, String authorName, Integer rating, 
                  String reviewText, LocalDateTime reviewDate, String productTitle) {
        this.productUrl = productUrl;
        this.source = source;
        this.authorName = authorName;
        this.rating = rating;
        this.reviewText = reviewText;
        this.reviewDate = reviewDate;
        this.productTitle = productTitle;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProductUrl() {
        return productUrl;
    }

    public void setProductUrl(String productUrl) {
        this.productUrl = productUrl;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getReviewText() {
        return reviewText;
    }

    public void setReviewText(String reviewText) {
        this.reviewText = reviewText;
    }

    public LocalDateTime getReviewDate() {
        return reviewDate;
    }

    public void setReviewDate(LocalDateTime reviewDate) {
        this.reviewDate = reviewDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getProductTitle() {
        return productTitle;
    }

    public void setProductTitle(String productTitle) {
        this.productTitle = productTitle;
    }

    @Override
    public String toString() {
        return "Review{" +
                "id=" + id +
                ", source='" + source + '\'' +
                ", authorName='" + authorName + '\'' +
                ", rating=" + rating +
                ", reviewDate=" + reviewDate +
                ", productTitle='" + productTitle + '\'' +
                '}';
    }
}
