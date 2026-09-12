package com.recruitspeakers.app.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("nps_ratings")
public class NpsRating {

    @Id
    private Long id;

    /**
     * ID выступления, которое оценивает аудитория.
     */
    private Long performanceId;

    /**
     * NPS-оценка.
     *
     * Допустимый диапазон: от 0 до 10.
     */
    private Integer score;

    /**
     * Необязательный комментарий аудитории.
     */
    private String comment;

    /**
     * Дата и время создания NPS-оценки.
     */
    private LocalDateTime createdAt;

    /**
     * Пустой конструктор нужен Spring Data JDBC.
     */
    public NpsRating() {
    }

    /**
     * Конструктор без ID и createdAt.
     */
    public NpsRating(
            Long performanceId,
            Integer score,
            String comment
    ) {
        this.performanceId = performanceId;
        this.score = score;
        this.comment = comment;
    }

    /**
     * Полный конструктор.
     */
    public NpsRating(
            Long id,
            Long performanceId,
            Integer score,
            String comment,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.performanceId = performanceId;
        this.score = score;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    // ============================================================
    // ID
    // ============================================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    // ============================================================
    // PERFORMANCE ID
    // ============================================================

    public Long getPerformanceId() {
        return performanceId;
    }

    public void setPerformanceId(Long performanceId) {
        this.performanceId = performanceId;
    }

    // ============================================================
    // SCORE
    // ============================================================

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    // ============================================================
    // COMMENT
    // ============================================================

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    // ============================================================
    // CREATED AT
    // ============================================================

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}