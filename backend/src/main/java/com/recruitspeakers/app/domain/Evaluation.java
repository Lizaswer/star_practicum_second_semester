package com.recruitspeakers.app.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("evaluations")
public class Evaluation {

    @Id
    private Long id;

    /**
     * ID выступления, которое оценивается.
     */
    private Long performanceId;

    /**
     * ID пользователя, который выставил оценку.
     */
    private Long evaluatorId;

    /**
     * Оценка структуры доклада: от 1 до 5.
     */
    private Integer scoreStructure;

    /**
     * Оценка экспертности: от 1 до 5.
     */
    private Integer scoreExpertise;

    /**
     * Оценка подачи материала: от 1 до 5.
     */
    private Integer scoreDelivery;

    /**
     * Оценка взаимодействия с аудиторией: от 1 до 5.
     */
    private Integer scoreAudience;

    /**
     * Оценка материалов: от 1 до 5.
     */
    private Integer scoreMaterials;

    /**
     * Рекомендуется ли спикер для дальнейшего развития.
     */
    private Boolean recommend;

    /**
     * Комментарий к оценке.
     * Максимальная длина — 1000 символов.
     */
    private String comment;

    /**
     * Дата и время создания оценки.
     */
    private LocalDateTime createdAt;

    /**
     * Пустой конструктор нужен Spring Data JDBC.
     */
    public Evaluation() {
    }

    /**
     * Конструктор без ID и даты создания.
     * Они устанавливаются при сохранении.
     */
    public Evaluation(
            Long performanceId,
            Long evaluatorId,
            Integer scoreStructure,
            Integer scoreExpertise,
            Integer scoreDelivery,
            Integer scoreAudience,
            Integer scoreMaterials,
            Boolean recommend,
            String comment
    ) {
        this.performanceId = performanceId;
        this.evaluatorId = evaluatorId;
        this.scoreStructure = scoreStructure;
        this.scoreExpertise = scoreExpertise;
        this.scoreDelivery = scoreDelivery;
        this.scoreAudience = scoreAudience;
        this.scoreMaterials = scoreMaterials;
        this.recommend = recommend;
        this.comment = comment;
    }

    /**
     * Полный конструктор.
     */
    public Evaluation(
            Long id,
            Long performanceId,
            Long evaluatorId,
            Integer scoreStructure,
            Integer scoreExpertise,
            Integer scoreDelivery,
            Integer scoreAudience,
            Integer scoreMaterials,
            Boolean recommend,
            String comment,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.performanceId = performanceId;
        this.evaluatorId = evaluatorId;
        this.scoreStructure = scoreStructure;
        this.scoreExpertise = scoreExpertise;
        this.scoreDelivery = scoreDelivery;
        this.scoreAudience = scoreAudience;
        this.scoreMaterials = scoreMaterials;
        this.recommend = recommend;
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
    // EVALUATOR ID
    // ============================================================

    public Long getEvaluatorId() {
        return evaluatorId;
    }

    public void setEvaluatorId(Long evaluatorId) {
        this.evaluatorId = evaluatorId;
    }

    // ============================================================
    // SCORE STRUCTURE
    // ============================================================

    public Integer getScoreStructure() {
        return scoreStructure;
    }

    public void setScoreStructure(Integer scoreStructure) {
        this.scoreStructure = scoreStructure;
    }

    // ============================================================
    // SCORE EXPERTISE
    // ============================================================

    public Integer getScoreExpertise() {
        return scoreExpertise;
    }

    public void setScoreExpertise(Integer scoreExpertise) {
        this.scoreExpertise = scoreExpertise;
    }

    // ============================================================
    // SCORE DELIVERY
    // ============================================================

    public Integer getScoreDelivery() {
        return scoreDelivery;
    }

    public void setScoreDelivery(Integer scoreDelivery) {
        this.scoreDelivery = scoreDelivery;
    }

    // ============================================================
    // SCORE AUDIENCE
    // ============================================================

    public Integer getScoreAudience() {
        return scoreAudience;
    }

    public void setScoreAudience(Integer scoreAudience) {
        this.scoreAudience = scoreAudience;
    }

    // ============================================================
    // SCORE MATERIALS
    // ============================================================

    public Integer getScoreMaterials() {
        return scoreMaterials;
    }

    public void setScoreMaterials(Integer scoreMaterials) {
        this.scoreMaterials = scoreMaterials;
    }

    // ============================================================
    // RECOMMEND
    // ============================================================

    public Boolean getRecommend() {
        return recommend;
    }

    public void setRecommend(Boolean recommend) {
        this.recommend = recommend;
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