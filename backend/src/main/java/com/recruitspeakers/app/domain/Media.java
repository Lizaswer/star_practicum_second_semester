package com.recruitspeakers.app.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("media")
public class Media {

    @Id
    private Long id;

    /**
     * ID выступления, к которому относится материал.
     */
    private Long performanceId;

    /**
     * Тип материала:
     * video
     * slides
     * article
     * other
     */
    private String mediaType;

    /**
     * Ссылка на материал.
     */
    private String url;

    /**
     * Название материала.
     */
    private String title;

    /**
     * Дата и время создания записи.
     */
    private LocalDateTime createdAt;

    /**
     * Пустой конструктор нужен Spring Data JDBC.
     */
    public Media() {
    }

    /**
     * Конструктор без ID и createdAt.
     */
    public Media(
            Long performanceId,
            String mediaType,
            String url,
            String title
    ) {
        this.performanceId = performanceId;
        this.mediaType = mediaType;
        this.url = url;
        this.title = title;
    }

    /**
     * Полный конструктор.
     */
    public Media(
            Long id,
            Long performanceId,
            String mediaType,
            String url,
            String title,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.performanceId = performanceId;
        this.mediaType = mediaType;
        this.url = url;
        this.title = title;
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
    // MEDIA TYPE
    // ============================================================

    public String getMediaType() {
        return mediaType;
    }

    public void setMediaType(String mediaType) {
        this.mediaType = mediaType;
    }

    // ============================================================
    // URL
    // ============================================================

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    // ============================================================
    // TITLE
    // ============================================================

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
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