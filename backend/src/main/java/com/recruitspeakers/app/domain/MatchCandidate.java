package com.recruitspeakers.app.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("match_candidates")
public class MatchCandidate {

    @Id
    private Long id;

    /**
     * ID выступления, для которого найден кандидат.
     */
    private Long performanceId;

    /**
     * ID пользователя-спикера, который является кандидатом.
     */
    private Long speakerId;

    /**
     * Процент совпадения.
     *
     * Например:
     * 85.0
     * 92.5
     * 100.0
     */
    private Double score;

    /**
     * ID пользователя, который проверил кандидата.
     *
     * До проверки может быть null.
     */
    private Long reviewedBy;

    /**
     * Дата и время проверки.
     *
     * До проверки может быть null.
     */
    private LocalDateTime reviewedAt;

    /**
     * Статус кандидата:
     *
     * pending
     * confirmed
     * rejected
     */
    private String status;

    public MatchCandidate() {
    }

    /**
     * Конструктор для нового кандидата.
     */
    public MatchCandidate(
            Long performanceId,
            Long speakerId,
            Double score,
            String status
    ) {
        this.performanceId = performanceId;
        this.speakerId = speakerId;
        this.score = score;
        this.status = status;
    }

    /**
     * Полный конструктор.
     */
    public MatchCandidate(
            Long id,
            Long performanceId,
            Long speakerId,
            Double score,
            Long reviewedBy,
            LocalDateTime reviewedAt,
            String status
    ) {
        this.id = id;
        this.performanceId = performanceId;
        this.speakerId = speakerId;
        this.score = score;
        this.reviewedBy = reviewedBy;
        this.reviewedAt = reviewedAt;
        this.status = status;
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
    // SPEAKER ID
    // ============================================================

    public Long getSpeakerId() {
        return speakerId;
    }

    public void setSpeakerId(Long speakerId) {
        this.speakerId = speakerId;
    }

    // ============================================================
    // SCORE
    // ============================================================

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    // ============================================================
    // REVIEWED BY
    // ============================================================

    public Long getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(Long reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    // ============================================================
    // REVIEWED AT
    // ============================================================

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    // ============================================================
    // STATUS
    // ============================================================

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}