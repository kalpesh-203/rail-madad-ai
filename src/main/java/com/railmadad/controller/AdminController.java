package com.railmadad.controller;

import com.railmadad.dto.ComplaintResult;
import com.railmadad.entity.*;
import com.railmadad.repository.*;
import com.railmadad.service.ComplaintService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
public class AdminController {
    private final ComplaintService service;
    private final UserRepository users;

    public AdminController(ComplaintService s, UserRepository u) {
        this.service = s;
        this.users = u;
    }

    @GetMapping({"/officer/complaints", "/admin/complaints"})
    public List<Complaint> queue() {
        return service.all();
    }

    @GetMapping({"/officer/complaints/solved", "/admin/complaints/solved"})
    public List<Complaint> solvedQueue() {
        return service.solved();
    }

    @PostMapping({"/officer/complaints/{number}/status", "/admin/complaints/{number}/status"})
    public ResponseEntity<?> updateStatus(
            @PathVariable String number,
            @RequestParam Enums.ComplaintStatus value,
            Authentication a) {
        ComplaintResult result = service.updateStatus(number, value, a != null ? a.getName() : null);
        Complaint c = result.complaint();
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("complaintNumber", c.getComplaintNumber());
        response.put("status", c.getStatus().name());
        response.put("message", "Complaint " + c.getComplaintNumber() + " status updated to " + c.getStatus().name());
        response.put("emailSent", false);
        return ResponseEntity.ok(response);
    }

    @PostMapping({"/officer/complaints/{number}/resolve", "/admin/complaints/{number}/resolve",
                  "/officer/complaints/{number}/solve", "/admin/complaints/{number}/solve"})
    public ResponseEntity<?> resolveComplaint(@PathVariable String number, Authentication a) {
        ComplaintResult result = service.updateStatus(number, Enums.ComplaintStatus.SOLVED, a != null ? a.getName() : null);
        Complaint c = result.complaint();
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("complaintNumber", c.getComplaintNumber());
        response.put("status", "SOLVED");
        response.put("message", "Complaint " + c.getComplaintNumber() + " solved successfully.");
        response.put("emailSent", false);
        return ResponseEntity.ok(response);
    }

    @PostMapping({"/officer/complaints/{number}/reject", "/admin/complaints/{number}/reject"})
    public ResponseEntity<?> rejectComplaint(
            @PathVariable String number,
            @RequestBody(required = false) Map<String, String> body,
            Authentication a) {
        String reason = body != null ? body.get("reason") : null;
        Map<String, Object> result = service.rejectComplaint(number, reason, a != null ? a.getName() : null);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/admin/users")
    public List<User> userList() {
        return users.findAll();
    }
}
