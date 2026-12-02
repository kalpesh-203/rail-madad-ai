package com.railmadad.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(name="complaints")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Complaint {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(name="complaint_number", nullable=false, unique=true, length=64)
    private String complaintNumber;

    @Column(name="reference_id", unique=true, length=64)
    private String referenceId;

    @JsonIgnore
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="passenger_id")
    private User passenger;

    @ManyToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="category_id")
    private Category category;

    @ManyToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="subcategory_id")
    private Subcategory subcategory;

    @ManyToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="department_id")
    private Department department;

    @JsonIgnore
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="assigned_officer_id")
    private User assignedOfficer;

    @Column(name="train_number", length=30)
    private String trainNumber;

    @Column(length=30)
    private String pnr;

    @Column(length=20)
    private String coach;

    @Column(length=20)
    private String berth;

    @Column(length=120)
    private String station;

    @Column(name="journey_date")
    private LocalDate journeyDate;

    @Column(name="passenger_email", length=255)
    private String passengerEmail;

    @Column(name="email_verified_at")
    private LocalDateTime emailVerifiedAt;

    @Column(name="language", length=10)
    private String language;

    @Column(nullable=false, columnDefinition="TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=30)
    private Enums.PriorityLevel priority = Enums.PriorityLevel.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=30)
    private Enums.ComplaintStatus status = Enums.ComplaintStatus.SUBMITTED;

    @Column(name="created_at", nullable=false)
    private LocalDateTime createdAt;

    @Column(name="updated_at", nullable=false)
    private LocalDateTime updatedAt;

    @JsonIgnore
    @OneToMany(mappedBy="complaint", cascade=CascadeType.ALL, orphanRemoval=true)
    private List<Attachment> attachments = new ArrayList<>();

    @PrePersist
    void create() { createdAt = LocalDateTime.now(); updatedAt = createdAt; }

    @PreUpdate
    void update() { updatedAt = LocalDateTime.now(); }

    @Transient
    public String getAssignedOfficerName() {
        return assignedOfficer != null ? assignedOfficer.getFullName() : null;
    }

    public Long getId() { return id; }
    public String getComplaintNumber() { return complaintNumber; }
    public void setComplaintNumber(String v) { complaintNumber = v; }
    public String getReferenceId() { return referenceId; }
    public void setReferenceId(String v) { referenceId = v; }
    public User getPassenger() { return passenger; }
    public void setPassenger(User v) { passenger = v; }
    public Category getCategory() { return category; }
    public void setCategory(Category v) { category = v; }
    public Subcategory getSubcategory() { return subcategory; }
    public void setSubcategory(Subcategory v) { subcategory = v; }
    public Department getDepartment() { return department; }
    public void setDepartment(Department v) { department = v; }
    public User getAssignedOfficer() { return assignedOfficer; }
    public void setAssignedOfficer(User v) { assignedOfficer = v; }
    public String getTrainNumber() { return trainNumber; }
    public void setTrainNumber(String v) { trainNumber = v; }
    public String getPnr() { return pnr; }
    public void setPnr(String v) { pnr = v; }
    public String getCoach() { return coach; }
    public void setCoach(String v) { coach = v; }
    public String getBerth() { return berth; }
    public void setBerth(String v) { berth = v; }
    public String getStation() { return station; }
    public void setStation(String v) { station = v; }
    public LocalDate getJourneyDate() { return journeyDate; }
    public void setJourneyDate(LocalDate v) { journeyDate = v; }
    public String getLanguage() { return language; }
    public void setLanguage(String v) { language = v; }
    public String getDescription() { return description; }
    public void setDescription(String v) { description = v; }
    public Enums.PriorityLevel getPriority() { return priority; }
    public void setPriority(Enums.PriorityLevel v) { priority = v; }
    public Enums.ComplaintStatus getStatus() { return status; }
    public void setStatus(Enums.ComplaintStatus v) { status = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public String getPassengerEmail() { return passengerEmail; }
    public void setPassengerEmail(String v) { passengerEmail = v; }
    public LocalDateTime getEmailVerifiedAt() { return emailVerifiedAt; }
    public void setEmailVerifiedAt(LocalDateTime v) { emailVerifiedAt = v; }
    public List<Attachment> getAttachments() { return attachments; }
}
