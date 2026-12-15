package com.opdlive.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.opdlive.enums.TokenStatus;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "opd_token")
public class Token {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer tokenNumber;

    private LocalDate visitDate;

    @Enumerated(EnumType.STRING)
    private TokenStatus status;

    private LocalDateTime createdAt;

    // Many tokens belong to one patient (foreign key column: patient_id)
    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private AppUser patient;

    // Many tokens belong to one clinic service (foreign key column: clinic_service_id)
    @ManyToOne
    @JoinColumn(name = "clinic_service_id", nullable = false)
    private ClinicService clinicService;

    public Token() {
    }

    // Fills createdAt automatically when the token is saved for the first time
    @PrePersist
    public void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getTokenNumber() { return tokenNumber; }
    public void setTokenNumber(Integer tokenNumber) { this.tokenNumber = tokenNumber; }

    public LocalDate getVisitDate() { return visitDate; }
    public void setVisitDate(LocalDate visitDate) { this.visitDate = visitDate; }

    public TokenStatus getStatus() { return status; }
    public void setStatus(TokenStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public AppUser getPatient() { return patient; }
    public void setPatient(AppUser patient) { this.patient = patient; }

    public ClinicService getClinicService() { return clinicService; }
    public void setClinicService(ClinicService clinicService) { this.clinicService = clinicService; }
}
