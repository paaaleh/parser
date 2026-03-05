package com.parser;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Главное приложение парсера отзывов
 * 
 * Включает:
 * - Spring Boot с Actuator для метрик
 * - Async для многопоточного парсинга
 * - Scheduling для периодического сбора
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
public class ReviewParserApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReviewParserApplication.class, args);
    }
}
