package com.railmadad.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record ComplaintTrackingDTO(
        String complaintNumber,
        String status,
        String priority,
        String category,
        String subcategory,
        String department,
        String trainNumber,
        String pnr,
        String fromStation,
        String toStation,
        String coach,
        String berth,
        LocalDate journeyDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        String assignedOfficer,
        String description,
        List<StatusHistoryItem> statusHistory
) {
    public record StatusHistoryItem(
            Long id,
            String oldStatus,
            String newStatus,
            String note,
            String changedBy,
            LocalDateTime createdAt
    ) {}
}
