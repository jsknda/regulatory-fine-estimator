package com.internship.tool.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "regulatory_fine")
public class RegulatoryFine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String companyName;
    private String regulation;
    private String jurisdiction;
    private String violationType;
    private String severity;
    private LocalDate incidentDate;
    private BigDecimal annualRevenue;
    private Integer affectedRecords;
    private Boolean repeatOffense;
    private String cooperationLevel;
    private String status;
    private BigDecimal estimatedFineMin;
    private BigDecimal estimatedFineMax;
    private Integer riskScore;
    @Column(columnDefinition = "TEXT")
    private String aiDescription;
    @Column(columnDefinition = "TEXT")
    private String aiRecommendations;
    private Boolean deleted = false;
    private String createdBy;
    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    @PreUpdate
    void touch() { updatedAt = Instant.now(); }

    public Long getId() { return id; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getRegulation() { return regulation; }
    public void setRegulation(String regulation) { this.regulation = regulation; }
    public String getJurisdiction() { return jurisdiction; }
    public void setJurisdiction(String jurisdiction) { this.jurisdiction = jurisdiction; }
    public String getViolationType() { return violationType; }
    public void setViolationType(String violationType) { this.violationType = violationType; }
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    public LocalDate getIncidentDate() { return incidentDate; }
    public void setIncidentDate(LocalDate incidentDate) { this.incidentDate = incidentDate; }
    public BigDecimal getAnnualRevenue() { return annualRevenue; }
    public void setAnnualRevenue(BigDecimal annualRevenue) { this.annualRevenue = annualRevenue; }
    public Integer getAffectedRecords() { return affectedRecords; }
    public void setAffectedRecords(Integer affectedRecords) { this.affectedRecords = affectedRecords; }
    public Boolean getRepeatOffense() { return repeatOffense; }
    public void setRepeatOffense(Boolean repeatOffense) { this.repeatOffense = repeatOffense; }
    public String getCooperationLevel() { return cooperationLevel; }
    public void setCooperationLevel(String cooperationLevel) { this.cooperationLevel = cooperationLevel; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getEstimatedFineMin() { return estimatedFineMin; }
    public void setEstimatedFineMin(BigDecimal estimatedFineMin) { this.estimatedFineMin = estimatedFineMin; }
    public BigDecimal getEstimatedFineMax() { return estimatedFineMax; }
    public void setEstimatedFineMax(BigDecimal estimatedFineMax) { this.estimatedFineMax = estimatedFineMax; }
    public Integer getRiskScore() { return riskScore; }
    public void setRiskScore(Integer riskScore) { this.riskScore = riskScore; }
    public String getAiDescription() { return aiDescription; }
    public void setAiDescription(String aiDescription) { this.aiDescription = aiDescription; }
    public String getAiRecommendations() { return aiRecommendations; }
    public void setAiRecommendations(String aiRecommendations) { this.aiRecommendations = aiRecommendations; }
    public Boolean getDeleted() { return deleted; }
    public void setDeleted(Boolean deleted) { this.deleted = deleted; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}

