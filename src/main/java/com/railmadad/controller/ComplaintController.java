package com.railmadad.controller;

import com.railmadad.dto.ComplaintRequest;
import com.railmadad.dto.ComplaintResult;
import com.railmadad.dto.ComplaintTrackingDTO;
import com.railmadad.entity.Complaint;
import com.railmadad.service.ComplaintService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {
    private final ComplaintService service;

    public ComplaintController(ComplaintService s) {
        this.service = s;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody @Valid ComplaintRequest r,
                                                      Authentication a) {
        // Only authenticated passengers can submit complaints
        if (a == null || !a.isAuthenticated() || "anonymousUser".equals(a.getName())) {
            return ResponseEntity.status(403).body(Map.of("message", "Authentication required. Please sign in first."));
        }
        // Use the authenticated passenger's email from the security context
        String email = a.getName().trim().toLowerCase();
        ComplaintResult result = service.submit(r, email);
        Complaint c = result.complaint();
        Map<String, Object> response = new java.util.LinkedHashMap<>();
        response.put("complaintNumber", c.getComplaintNumber());
        response.put("status", c.getStatus().name());
        response.put("id", c.getId());
        response.put("category", c.getCategory() != null ? c.getCategory().getName() : "General");
        response.put("message", "Complaint registered successfully.");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/track/{number}")
    public ResponseEntity<ComplaintTrackingDTO> track(@PathVariable String number) {
        ComplaintTrackingDTO dto = service.track(number);
        return ResponseEntity.ok(dto);
    }
}