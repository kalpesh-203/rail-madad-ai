package com.railmadad.service;

import com.railmadad.ai.AiOrchestratorService;
import com.railmadad.dto.ComplaintRequest;
import com.railmadad.dto.ComplaintResult;
import com.railmadad.dto.ComplaintTrackingDTO;
import com.railmadad.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import com.railmadad.entity.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ComplaintService {
    private static final Logger log = LoggerFactory.getLogger(ComplaintService.class);
    private final ComplaintRepository complaints;
    private final UserRepository users;
    private final CategoryRepository categories;
    private final SubcategoryRepository subs;
    private final DepartmentRepository departments;
    private final StatusHistoryRepository history;
    private final AiAnalysisRepository aiAnalysisRepo;
    private final FeedbackRepository feedbackRepo;
    private final AttachmentRepository attachmentRepo;
    private final AiOrchestratorService ai;
    private final AiTriageRunner triageRunner;

    public ComplaintService(
            ComplaintRepository c,
            UserRepository u,
            CategoryRepository cat,
            SubcategoryRepository s,
            DepartmentRepository d,
            StatusHistoryRepository h,
            AiAnalysisRepository ar,
            FeedbackRepository fr,
            AttachmentRepository at,
            AiOrchestratorService a,
            AiTriageRunner tr) {
        this.complaints = c;
        this.users = u;
        this.categories = cat;
        this.subs = s;
        this.departments = d;
        this.history = h;
        this.aiAnalysisRepo = ar;
        this.feedbackRepo = fr;
        this.attachmentRepo = at;
        this.ai = a;
        this.triageRunner = tr;
    }

    @Transactional
    public ComplaintResult submit(ComplaintRequest r, String finalEmail) {
        String email;
        if (finalEmail != null && !finalEmail.isBlank()) {
            email = finalEmail.trim().toLowerCase();
        } else {
            // No email provided: create a guest passenger record for persistence
            email = "guest-" + UUID.randomUUID().toString().substring(0, 8).toLowerCase() + "@railmadad.local";
        }
        User passenger = users.findByEmail(email)
            .orElseGet(() -> {
                User u = new User();
                u.setEmail(email);
                u.setFullName("Passenger (" + email + ")");
                u.setPassword(UUID.randomUUID().toString());
                u.setRoles(Set.of(Enums.Role.PASSENGER));
                return users.save(u);
            });

        Category cat = null;
        if (r.categoryId() != null) {
            cat = categories.findById(r.categoryId()).orElse(null);
        }
        if (cat == null) {
            cat = categories.findByNameIgnoreCase("Other")
                .orElseGet(() -> categories.findAll().stream().findFirst().orElseThrow(() -> new IllegalArgumentException("No categories configured")));
        }

        Complaint c = new Complaint();
        c.setComplaintNumber("RM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        c.setPassenger(passenger);
        c.setPassengerEmail(email);
        c.setEmailVerifiedAt(LocalDateTime.now());
        c.setCategory(cat);

        if (r.subcategoryId() != null) {
            c.setSubcategory(subs.findById(r.subcategoryId()).orElse(null));
        }
        c.setTrainNumber(r.trainNumber());
        c.setPnr(r.pnr());
        c.setCoach(r.coach());
        c.setBerth(r.berth());
        c.setStation(r.station());
        c.setJourneyDate(r.journeyDate());
        c.setLanguage(r.language() != null && !r.language().isBlank() ? r.language() : "EN");
        c.setDescription(r.description());

        Complaint saved = complaints.saveAndFlush(c);

        String referenceId = "RM-" + java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE) + "-" + String.format("%05d", saved.getId());
        saved.setReferenceId(referenceId);
        saved.setComplaintNumber(referenceId);
        complaints.saveAndFlush(saved);

        addHistory(saved, null, Enums.ComplaintStatus.SUBMITTED, passenger, "Complaint registered by " + passenger.getFullName());
        log.info("Complaint saved; referenceId={} passenger_email set: {}", referenceId, saved.getPassengerEmail() != null && !saved.getPassengerEmail().isBlank());

        triageRunner.run(saved.getId());
        return new ComplaintResult(saved);
    }

    public List<Complaint> all() {
        return complaints.findAllOrderByPriorityHierarchy();
    }

    public List<Complaint> solved() {
        return complaints.findAllSolved();
    }

    public Complaint get(String number) {
        return complaints.findByComplaintNumber(number.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Complaint not found with ID: " + number));
    }

    @Transactional(readOnly = true)
    public ComplaintTrackingDTO track(String number) {
        Complaint c = complaints.findByComplaintNumberForTracking(number.toUpperCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Complaint not found with ID: " + number));
        var histories = history.findByComplaintIdOrderByCreatedAtAsc(c.getId());
        var historyDtos = histories.stream().map(h -> new ComplaintTrackingDTO.StatusHistoryItem(
                h.getId(),
                h.getOldStatus() != null ? h.getOldStatus().name() : null,
                h.getNewStatus() != null ? h.getNewStatus().name() : null,
                h.getNote(),
                h.getChangedBy() != null ? h.getChangedBy().getFullName() : "System / Railway Officer",
                h.getCreatedAt()
        )).toList();
        return new ComplaintTrackingDTO(
                c.getComplaintNumber(),
                c.getStatus() != null ? c.getStatus().name() : null,
                c.getPriority() != null ? c.getPriority().name() : null,
                c.getCategory() != null ? c.getCategory().getName() : null,
                c.getSubcategory() != null ? c.getSubcategory().getName() : null,
                c.getDepartment() != null ? c.getDepartment().getName() : null,
                c.getTrainNumber(),
                c.getPnr(),
                null,
                c.getStation(),
                c.getCoach(),
                c.getBerth(),
                c.getJourneyDate(),
                c.getCreatedAt(),
                c.getUpdatedAt(),
                c.getAssignedOfficer() != null ? c.getAssignedOfficer().getFullName() : null,
                c.getDescription(),
                historyDtos
        );
    }

    public List<StatusHistory> getHistories(Long complaintId) {
        return history.findByComplaintIdOrderByCreatedAtAsc(complaintId);
    }

    @Transactional
    public ComplaintResult updateStatus(String number, Enums.ComplaintStatus next, String email) {
        Complaint c = get(number);
        User by = email != null ? users.findByEmail(email).orElse(null) : null;
        var old = c.getStatus();
        c.setStatus(next);
        if (by != null) {
            c.setAssignedOfficer(by);
        }
        addHistory(c, old, next, by, "Status updated by " + (by != null ? by.getFullName() : "officer"));
        Complaint saved = complaints.saveAndFlush(c);

        return new ComplaintResult(saved);
    }

    @Transactional
    public Map<String, Object> rejectComplaint(String number, String reason, String email) {
        Complaint c = get(number);
        User by = email != null ? users.findByEmail(email).orElse(null) : null;
        var old = c.getStatus();

        // 1. Record rejection audit history before removal
        addHistory(c, old, Enums.ComplaintStatus.REJECTED, by, 
            reason != null && !reason.isBlank() ? "Rejected: " + reason.trim() : "Complaint rejected by officer/admin");

        Long complaintId = c.getId();
        String complaintNum = c.getComplaintNumber();

        // 2. Clear related records safely to prevent FK constraint issues
        aiAnalysisRepo.findByComplaintId(complaintId).ifPresent(aiAnalysisRepo::delete);
        feedbackRepo.findByComplaintId(complaintId).ifPresent(feedbackRepo::delete);
        var attachments = attachmentRepo.findByComplaintId(complaintId);
        if (!attachments.isEmpty()) {
            attachmentRepo.deleteAll(attachments);
        }
        var histories = history.findByComplaintIdOrderByCreatedAtAsc(complaintId);
        if (!histories.isEmpty()) {
            history.deleteAll(histories);
        }

        // 3. Delete from active complaints database
        complaints.delete(c);

        return Map.of(
            "success", true,
            "complaintNumber", complaintNum,
            "status", "REJECTED",
            "message", "Complaint " + complaintNum + " rejected and removed from active database."
        );
    }

    private void addHistory(Complaint c, Enums.ComplaintStatus old, Enums.ComplaintStatus next, User by, String note) {
        StatusHistory h = new StatusHistory();
        h.setComplaint(c);
        h.setOldStatus(old);
        h.setNewStatus(next);
        h.setChangedBy(by);
        h.setNote(note);
        history.save(h);
    }
}