package com.recruitspeakers.app.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("speakers")
public class Speaker {

    @Id
    private Long id;

    @Column("user_id")
    private Long userId;

    private String city;

    private String position;

    @Column("external_talks_count")
    private Integer externalTalksCount;

    private Double nps;

    private String potential;

    @Column("promotion_candidate")
    private Boolean promotionCandidate;

    public Speaker() {
    }

    public Speaker(
            Long id,
            Long userId,
            String city,
            String position,
            Integer externalTalksCount,
            Double nps,
            String potential,
            Boolean promotionCandidate
    ) {
        this.id = id;
        this.userId = userId;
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
    // USER ID
    // ============================================================

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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

    private String sberId;
    private Boolean isVerified;
    private java.time.LocalDateTime createdAt;
    public String getSberId() {return sberId;}
    public void setSberId(String v) {sberId=v;}
    public Boolean getIsVerified() {return isVerified;}
    public void setIsVerified(Boolean v) {isVerified=v;}
    public java.time.LocalDateTime getCreatedAt() {return createdAt;}
    public void setCreatedAt(java.time.LocalDateTime v) {createdAt=v;}
}
