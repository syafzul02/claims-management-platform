package com.example.claims.claim.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "claims")
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String claimNumber;

    @Column(nullable = false)
    private String claimantEmail;

    private String assignedOfficerEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimStatus status;

    @Column(nullable = false)
    private LocalDate incidentDate;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false)
    private String market;

    @Column(nullable = false, length = 3)
    private String currency;

    // Financial amounts use BigDecimal for monetary accuracy.
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal claimedAmount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal estimatedLiability;

    @Column(precision = 19, scale = 2)
    private BigDecimal approvedAmount;

    @Column(precision = 19, scale = 2)
    private BigDecimal settledAmount;

    @Column(length = 1000)
    private String rejectionReason;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    // Supports concurrent update detection.
    @Version
    private Long version;

    // Required by JPA.
    protected Claim() {
    }

    // Constructor for creating a new claim.
    public Claim(
            String claimantEmail,
            ClaimType type,
            LocalDate incidentDate,
            String description,
            String market,
            String currency,
            BigDecimal claimedAmount
    ) {
        this.claimNumber = "CLM-" + UUID.randomUUID();
        this.claimantEmail = claimantEmail;
        this.type = type;
        this.incidentDate = incidentDate;
        this.description = description;
        this.market = market;
        this.currency = currency;
        this.claimedAmount = claimedAmount;
        this.estimatedLiability = claimedAmount;
        this.status = ClaimStatus.SUBMITTED;
    }

    // Automatically set timestamps when inserting a claim.
    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    // Automatically update the timestamp when modifying a claim.
    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    // Assign a submitted claim to a claims officer.
    public void assignTo(String officerEmail) {

        if (status != ClaimStatus.SUBMITTED ||
                assignedOfficerEmail != null) {

            throw new IllegalStateException(
                    "Claim is no longer available for assignment"
            );
        }

        this.assignedOfficerEmail = officerEmail;
        this.status = ClaimStatus.UNDER_REVIEW;
    }

    // Approve a claim and determine the settlement amount.
    public void approve(BigDecimal amount) {

        if (status != ClaimStatus.UNDER_REVIEW) {
            throw new IllegalStateException(
                    "Only claims under review can be approved"
            );
        }

        if (amount == null ||
                amount.signum() <= 0 ||
                amount.compareTo(claimedAmount) > 0) {

            throw new IllegalArgumentException(
                    "Approved amount must be positive " +
                    "and cannot exceed the claimed amount"
            );
        }

        this.approvedAmount = amount;
        this.estimatedLiability = amount;
        this.status = ClaimStatus.APPROVED;
    }

    // Reject a claim and record the reason.
    public void reject(String reason) {

        if (status != ClaimStatus.UNDER_REVIEW) {
            throw new IllegalStateException(
                    "Only claims under review can be rejected"
            );
        }

        this.rejectionReason = reason;
        this.estimatedLiability = BigDecimal.ZERO;
        this.status = ClaimStatus.REJECTED;
    }

    // Record a full settlement for an approved claim.
    public void settle() {

        if (status != ClaimStatus.APPROVED) {
            throw new IllegalStateException(
                    "Only approved claims can be settled"
            );
        }

        this.settledAmount = this.approvedAmount;
        this.status = ClaimStatus.SETTLED;
    }
    
    // Request more information from the claimant.
    public void requestInformation() {

        if (status != ClaimStatus.UNDER_REVIEW) {
            throw new IllegalStateException(
                    "Only claims under review can request information"
            );
        }

        this.status = ClaimStatus.AWAITING_INFORMATION;
    }

    // Resume assessment when the claimant responds.
    public void receiveInformation() {

        if (status != ClaimStatus.AWAITING_INFORMATION) {
            throw new IllegalStateException(
                    "Claim is not awaiting information"
            );
        }

        this.status = ClaimStatus.UNDER_REVIEW;
    }
    // Getters

    public UUID getId() {
        return id;
    }

    public String getClaimNumber() {
        return claimNumber;
    }

    public String getClaimantEmail() {
        return claimantEmail;
    }

    public String getAssignedOfficerEmail() {
        return assignedOfficerEmail;
    }

    public ClaimType getType() {
        return type;
    }

    public ClaimStatus getStatus() {
        return status;
    }

    public LocalDate getIncidentDate() {
        return incidentDate;
    }

    public String getDescription() {
        return description;
    }

    public String getMarket() {
        return market;
    }

    public String getCurrency() {
        return currency;
    }

    public BigDecimal getClaimedAmount() {
        return claimedAmount;
    }

    public BigDecimal getEstimatedLiability() {
        return estimatedLiability;
    }

    public BigDecimal getApprovedAmount() {
        return approvedAmount;
    }

    public BigDecimal getSettledAmount() {
        return settledAmount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Long getVersion() {
        return version;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }
}