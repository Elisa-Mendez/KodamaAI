package com.kodama.ai.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "leads")
public class Lead extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conversation_id")
    private Conversation conversation;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(name = "interested_age")
    private Integer interestedAge;

    @Column(name = "guardian_name", length = 120)
    private String guardianName;

    @Column(name = "phone", nullable = false, length = 40)
    private String phone;

    @Column(name = "email", length = 120)
    private String email;

    @Column(name = "discipline_interest", nullable = false, length = 60)
    private String disciplineInterest;

    @Column(name = "previous_experience", length = 150)
    private String previousExperience;

    @Column(name = "modality_interest", length = 80)
    private String modalityInterest;

    @Column(name = "comments", columnDefinition = "TEXT")
    private String comments;

    @Column(name = "consent_given", nullable = false)
    private boolean consentGiven = false;

    @Column(name = "consent_timestamp")
    private Instant consentTimestamp;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private LeadStatus status = LeadStatus.NEW;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Conversation getConversation() {
        return conversation;
    }

    public void setConversation(Conversation conversation) {
        this.conversation = conversation;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Integer getInterestedAge() {
        return interestedAge;
    }

    public void setInterestedAge(Integer interestedAge) {
        this.interestedAge = interestedAge;
    }

    public String getGuardianName() {
        return guardianName;
    }

    public void setGuardianName(String guardianName) {
        this.guardianName = guardianName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDisciplineInterest() {
        return disciplineInterest;
    }

    public void setDisciplineInterest(String disciplineInterest) {
        this.disciplineInterest = disciplineInterest;
    }

    public String getPreviousExperience() {
        return previousExperience;
    }

    public void setPreviousExperience(String previousExperience) {
        this.previousExperience = previousExperience;
    }

    public String getModalityInterest() {
        return modalityInterest;
    }

    public void setModalityInterest(String modalityInterest) {
        this.modalityInterest = modalityInterest;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public boolean isConsentGiven() {
        return consentGiven;
    }

    public void setConsentGiven(boolean consentGiven) {
        this.consentGiven = consentGiven;
    }

    public Instant getConsentTimestamp() {
        return consentTimestamp;
    }

    public void setConsentTimestamp(Instant consentTimestamp) {
        this.consentTimestamp = consentTimestamp;
    }

    public LeadStatus getStatus() {
        return status;
    }

    public void setStatus(LeadStatus status) {
        this.status = status;
    }
}
