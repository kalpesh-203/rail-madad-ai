package com.railmadad.repository;
import com.railmadad.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface StatusHistoryRepository extends JpaRepository<StatusHistory,Long> {
 List<StatusHistory> findByComplaintIdOrderByCreatedAtAsc(Long complaintId);
}
