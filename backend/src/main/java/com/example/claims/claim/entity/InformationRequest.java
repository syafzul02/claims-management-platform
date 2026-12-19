package com.example.claims.claim.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "information_requests")
public class InformationRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "claim_id", nullable = false)
    private Claim claim;

    @Column(nullable = false, length = 2000)
    private String question;

    @Column(length = 2000)
    private String response;

    @Column(nullable = false)
    private Instant createdAt;

    private Instant respondedAt;

    protected InformationRequest() {
    }

    public InformationRequest(Claim claim, String question) {

        this.claim = claim;
        this.question = question;
        this.createdAt = Instant.now();
    }

    // Record the claimant's response.
    public void answer(String response) {

        if (this.response != null) {
            throw new IllegalStateException(
                    "Information request has already been answered"
            );
        }

        this.response = response;
        this.respondedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getQuestion() {
        return question;
    }

    public String getResponse() {
        return response;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getRespondedAt() {
        return respondedAt;
    }
}