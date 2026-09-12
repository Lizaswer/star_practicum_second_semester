package com.recruitspeakers.app.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("users")
public class User {

    @Id
    private Long id;

    private String name;
    private String email;
    private String role;
    private String bio;

    /**
     * BCrypt-хеш пароля.
     *
     * Хранится в БД, но никогда не должен возвращаться
     * клиенту через REST API.
     */
    @JsonIgnore
    private String passwordHash;

    /**
     * Дополнительные данные о спикере.
     */
    private String city;
    private String position;
    private Integer externalTalksCount;
    private Double nps;
    private String potential;
    private Boolean promotionCandidate;

    /**
     * Пустой конструктор нужен Spring Data JDBC.
     */
    public User() {
    }

    /**
     * Старый конструктор.
     * Оставляем для совместимости с существующим кодом.
     */
    public User(
            Long id,
            String name,
            String email,
            String role,
            String bio
    ) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.bio = bio;
    }

    /**
     * Полный конструктор пользователя.
     */
    public User(
            Long id,
            String name,
            String email,
            String role,
            String bio,
            String city,
            String position,
            Integer externalTalksCount,
            Double nps,
            String potential,
            Boolean promotionCandidate
    ) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.bio = bio;
        this.city = city;
        this.position = position;
        this.externalTalksCount = externalTalksCount;
        this.nps = nps;
        this.potential = potential;
        this.promotionCandidate = promotionCandidate;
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
    // NAME
    // ============================================================

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // ============================================================
    // EMAIL
    // ============================================================

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // ============================================================
    // ROLE
    // ============================================================

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    // ============================================================
    // BIO
    // ============================================================

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    // ============================================================
    // PASSWORD HASH
    // ============================================================

    /**
     * Пароль хранится только в виде BCrypt-хеша.
     *
     * @JsonIgnore гарантирует, что поле не попадёт
     * в JSON-ответ API.
     */
    @JsonIgnore
    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    // ============================================================
    // CITY
    // ============================================================

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    // ============================================================
    // POSITION
    // ============================================================

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    // ============================================================
    // EXTERNAL TALKS COUNT
    // ============================================================

    public Integer getExternalTalksCount() {
        return externalTalksCount;
    }

    public void setExternalTalksCount(Integer externalTalksCount) {
        this.externalTalksCount = externalTalksCount;
    }

    // ============================================================
    // NPS
    // ============================================================

    public Double getNps() {
        return nps;
    }

    public void setNps(Double nps) {
        this.nps = nps;
    }

    // ============================================================
    // POTENTIAL
    // ============================================================

    public String getPotential() {
        return potential;
    }

    public void setPotential(String potential) {
        this.potential = potential;
    }

    // ============================================================
    // PROMOTION CANDIDATE
    // ============================================================

    public Boolean getPromotionCandidate() {
        return promotionCandidate;
    }

    public void setPromotionCandidate(Boolean promotionCandidate) {
        this.promotionCandidate = promotionCandidate;
    }
}