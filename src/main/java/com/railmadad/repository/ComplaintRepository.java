package com.railmadad.repository;

import com.railmadad.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.*;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    @Query("""
        SELECT c FROM Complaint c
        LEFT JOIN FETCH c.category
        LEFT JOIN FETCH c.subcategory
        LEFT JOIN FETCH c.department
        LEFT JOIN FETCH c.assignedOfficer
        WHERE c.complaintNumber = :n
    """)
    Optional<Complaint> findByComplaintNumberForTracking(String n);

    Optional<Complaint> findByComplaintNumber(String n);

    List<Complaint> findAllByOrderByCreatedAtDesc();

    List<Complaint> findByStatusOrderByCreatedAtDesc(Enums.ComplaintStatus s);

    @Query("""
        SELECT c FROM Complaint c
        WHERE c.status <> com.railmadad.entity.Enums$ComplaintStatus.SOLVED
        ORDER BY
            CASE c.priority
                WHEN com.railmadad.entity.Enums$PriorityLevel.CRITICAL THEN 1
                WHEN com.railmadad.entity.Enums$PriorityLevel.HIGH THEN 2
                WHEN com.railmadad.entity.Enums$PriorityLevel.MEDIUM THEN 3
                WHEN com.railmadad.entity.Enums$PriorityLevel.LOW THEN 4
                ELSE 5
            END ASC,
            c.createdAt DESC
    """)
    List<Complaint> findAllOrderByPriorityHierarchy();

    @Query("""
        SELECT c FROM Complaint c
        WHERE c.status = com.railmadad.entity.Enums$ComplaintStatus.SOLVED
        ORDER BY c.updatedAt DESC
    """)
    List<Complaint> findAllSolved();
}
